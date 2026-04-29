from flask import Blueprint, make_response, request, send_file
from pydantic import ValidationError
import os

from ..build_adapter import producer, consumer
from ..build_adapter.model.adapter_request import AdapterRequest
from ..dto import AsyncApiRequest, AsyncApiType
from ..dto.async_api import BuildAdapterRequest
from ..event_environment import generate_environment
from ..installer_tool import generate_installers
from ..services.async_api_service import AsyncApiService
from ..constants import topic_name_template
from ..utils.templates import full_topic_name_template
from ..startup import app as startup_app

adapter_blueprint = Blueprint("adapter_blueprint", __name__)


@adapter_blueprint.route('/test', methods=['GET'])
def test_endpoint():
    """Endpoint de prueba para verificar que el blueprint funciona"""
    return make_response({
        "status": "success",
        "message": "Endpoint de adapters funcionando correctamente"
    }), 200


@adapter_blueprint.route('/download/<path:filename>', methods=['GET'])
def download_installer(filename):
    """Endpoint para descargar archivos ZIP del instalador"""
    try:
        # Obtener ruta de salida desde configuración
        output_path = startup_app.get_environment().get_property("folders.output")
        output_path = os.path.abspath(output_path)
        
        print(f"🔍 Descargando archivo: {filename}")
        print(f"   📁 Directorio de salida: {output_path}")
        
        # Construir ruta completa del archivo
        file_path = os.path.join(output_path, filename)
        print(f"   📄 Ruta completa: {file_path}")
        
        # Verificar que el archivo existe
        if not os.path.exists(file_path):
            print(f"   ❌ Archivo no encontrado: {file_path}")
            # Listar archivos en el directorio para debugging
            if os.path.exists(output_path):
                files = os.listdir(output_path)
                zip_files = [f for f in files if f.endswith('.zip')]
                print(f"   📋 Archivos ZIP encontrados en {output_path}: {zip_files}")
            return make_response({
                "status": "error",
                "message": f"Archivo no encontrado: {filename}",
                "output_path": output_path,
                "file_path": file_path
            }), 404
        
        # Verificar que el archivo está dentro del directorio permitido (seguridad)
        abs_file_path = os.path.abspath(file_path)
        abs_output_path = os.path.abspath(output_path)
        if not abs_file_path.startswith(abs_output_path):
            print(f"   ❌ Acceso denegado: archivo fuera del directorio permitido")
            return make_response({
                "status": "error",
                "message": "Acceso denegado"
            }), 403
        
        print(f"   ✅ Enviando archivo: {filename}")
        # Enviar el archivo
        return send_file(
            file_path,
            as_attachment=True,
            download_name=filename,
            mimetype='application/zip'
        )
    except Exception as e:
        import traceback
        error_trace = traceback.format_exc()
        print(f"   ❌ Error al descargar archivo: {str(e)}")
        print(f"   Traceback: {error_trace}")
        return make_response({
            "status": "error",
            "message": f"Error al descargar archivo: {str(e)}",
            "trace": error_trace
        }), 500


class AdapterController:
    @staticmethod
    @adapter_blueprint.route('/generate-adapter', methods=['POST'])
    def generate_adapter():
        """Endpoint para generar adaptadores - Ruta: /adapters/generate-adapter"""
        payload = request.get_json()
        if not payload:
            return make_response({
                "status": "error",
                "message": "Request body is required",
                "details": "El cuerpo de la solicitud no puede estar vacío"
            }), 400
        
        language = request.headers.get("x-idioma", "en")
        
        try:
            build_adapter_req : BuildAdapterRequest = BuildAdapterRequest(**payload)
        except ValidationError as e:
            errors = []
            for error in e.errors():
                field = " -> ".join(str(loc) for loc in error["loc"])
                errors.append(f"{field}: {error['msg']}")
            return make_response({
                "status": "error",
                "message": "Validation error in BuildAdapterRequest",
                "details": errors
            }), 400
        
        async_api_data = payload.get("asyncApiData")
        if not async_api_data:
            return make_response({
                "status": "error",
                "message": "asyncApiData is required",
                "details": "El campo 'asyncApiData' es obligatorio en el request"
            }), 400
        
        # Logging detallado de lo que se recibe de Postman
        print("=" * 80)
        print("📥 DATOS RECIBIDOS DE POSTMAN:")
        print("=" * 80)
        print(f"🔍 Payload completo (asyncApiData):")
        import json
        print(json.dumps(async_api_data, indent=2, ensure_ascii=False, default=str))
        print("")
        print(f"📋 Campos principales de asyncApiData:")
        print(f"   - unidad: '{async_api_data.get('unidad', 'NO ENCONTRADO')}' (tipo: {type(async_api_data.get('unidad')).__name__})")
        print(f"   - dominio: '{async_api_data.get('dominio', 'NO ENCONTRADO')}' (tipo: {type(async_api_data.get('dominio')).__name__})")
        print(f"   - prueba: '{async_api_data.get('prueba', 'NO ENCONTRADO')}' (tipo: {type(async_api_data.get('prueba')).__name__})")
        print(f"   - version: {async_api_data.get('version', 'NO ENCONTRADO')} (tipo: {type(async_api_data.get('version')).__name__})")
        print(f"   - tipoAsyncApi: '{async_api_data.get('tipoAsyncApi', 'NO ENCONTRADO')}'")
        print(f"   - topicos (cantidad): {len(async_api_data.get('topicos', []))}")
        print("")
        print(f"📋 Todos los campos disponibles en asyncApiData:")
        for key, value in async_api_data.items():
            if key != 'topicos':  # topicos se muestra por separado
                print(f"   - {key}: {value} (tipo: {type(value).__name__})")
        print("")
        print(f"📋 Detalles de cada tópico:")
        for idx, topico in enumerate(async_api_data.get('topicos', [])):
            print(f"   Tópico {idx + 1}:")
            print(f"      - nombre: '{topico.get('nombre', 'NO ENCONTRADO')}'")
            print(f"      - version: {topico.get('version', 'NO ENCONTRADO')} (tipo: {type(topico.get('version')).__name__})")
            print(f"      - accion: '{topico.get('accion', 'NO ENCONTRADO')}' (tipo: {type(topico.get('accion')).__name__})")
            print(f"      - unit: '{topico.get('unit', 'NO ENCONTRADO')}'")
            print(f"      - domain: '{topico.get('domain', 'NO ENCONTRADO')}'")
            print(f"      - Todos los campos del tópico: {list(topico.keys())}")
        print("=" * 80)
        print("")
        
        try:
            async_api_request: AsyncApiRequest = AsyncApiRequest(**async_api_data)
        except ValidationError as e:
            errors = []
            for error in e.errors():
                field = " -> ".join(str(loc) for loc in error["loc"])
                errors.append(f"{field}: {error['msg']}")
            return make_response({
                "status": "error",
                "message": "Validation error in asyncApiData",
                "details": errors
            }), 400
        
        # Validación específica para consumer: los tópicos deben tener unit, domain y version
        if async_api_request.tipoAsyncApi == AsyncApiType.CONSUMER:
            missing_fields = []
            for idx, topic in enumerate(async_api_request.topicos):
                if not topic.unit:
                    missing_fields.append(f"topicos[{idx}].unit es requerido para consumer")
                if not topic.domain:
                    missing_fields.append(f"topicos[{idx}].domain es requerido para consumer")
                if topic.version is None:
                    missing_fields.append(f"topicos[{idx}].version es requerido para consumer")
            
            if missing_fields:
                return make_response({
                    "status": "error",
                    "message": "Validation error: campos requeridos faltantes para consumer",
                    "details": missing_fields
                }), 400
        
        try:
            response = AsyncApiService.generar(async_api_request)
            yml_str = str(response.read(), "utf-8")
        except Exception as e:
            return make_response({
                "status": "error",
                "message": "Error al generar AsyncAPI",
                "details": str(e)
            }), 500

        try:
            envrionment = payload.get("environment", None)
            offline = payload.get("offline", False)
            # No crear tópicos en Kafka cuando se genera el adapter, solo usar datos de Postman
            generate_environment(yml_str, False, environment=envrionment, offline=offline)
        except Exception as e:
            return make_response({
                "status": "error",
                "message": "Error al generar environment",
                "details": str(e)
            }), 500

        try:
            if async_api_request.tipoAsyncApi == AsyncApiType.PRODUCER:
                topics = []
                print("=" * 80)
                print("🔨 CONSTRUYENDO NOMBRES DE TÓPICOS:")
                print("=" * 80)
                for idx, topic in enumerate(async_api_request.topicos):
                    print(f"")
                    print(f"📋 Procesando tópico {idx + 1}:")
                    print(f"   📥 Datos del tópico:")
                    print(f"      - topic.nombre: '{topic.nombre}'")
                    print(f"      - topic.version: {topic.version}")
                    print(f"      - topic.accion: {topic.accion}")
                    print(f"      - topic.accion.value: '{topic.accion.value}'")
                    print(f"   📥 Datos de asyncApiData:")
                    print(f"      - asyncApiData.unidad: '{async_api_request.unidad}'")
                    print(f"      - asyncApiData.dominio: '{async_api_request.dominio}'")
                    print(f"      - asyncApiData.version: {async_api_request.version}")
                    
                    # Generar nombre del tópico desde los datos de Postman
                    print(f"   🔧 Llamando topic_name_template con:")
                    print(f"      - asyncData.unidad: '{async_api_request.unidad}'")
                    print(f"      - asyncData.dominio: '{async_api_request.dominio}'")
                    print(f"      - topic.version: {topic.version}")
                    print(f"      - topic.nombre: '{topic.nombre}'")
                    print(f"      - topic.accion.value: '{topic.accion.value}'")
                    
                    topic_name = topic_name_template(async_api_request, topic)
                    
                    print(f"   ✅ Nombre generado: '{topic_name}'")
                    print(f"   📝 Formato esperado: TP-{async_api_request.unidad}-{async_api_request.dominio}-V{topic.version}-{topic.nombre}-{topic.accion.value}")
                    print(f"   🔍 Comparación:")
                    expected = f"TP-{async_api_request.unidad}-{async_api_request.dominio}-V{topic.version}-{topic.nombre}-{topic.accion.value}".replace(" ", "-").upper()
                    print(f"      - Esperado: '{expected}'")
                    print(f"      - Generado: '{topic_name}'")
                    print(f"      - ¿Coinciden?: {'✅ SÍ' if topic_name == expected else '❌ NO'}")
                    
                    topics.append(topic_name)
                print("=" * 80)
                print("")
            else:
                # Para consumer, usar unit, domain y version de cada tópico
                topics = [f"{full_topic_name_template(topic.unit, topic.domain, topic.version, topic.nombre, topic.accion.value)}" for topic in  async_api_request.topicos]
        except Exception as e:
            import traceback
            error_trace = traceback.format_exc()
            print(f"❌ Error al construir nombres de tópicos: {e}")
            print(f"   Trace: {error_trace}")
            return make_response({
                "status": "error",
                "message": "Error al construir nombres de tópicos",
                "details": str(e),
                "trace": error_trace if payload.get("debug", False) else None
            }), 500

        offline = payload.get("offline", False)
        jdk = build_adapter_req.jdk
        lang = language
        # Procesar springVersion: extraer solo el número mayor (ej: "3.0.0" -> 3, "2.7.0" -> 2)
        spring_version_raw = build_adapter_req.springVersion
        if isinstance(spring_version_raw, str):
            spring = int(spring_version_raw.split('.')[0])
        else:
            spring = int(spring_version_raw)
        suffix = payload.get("suffix", None)
        adapter_version = build_adapter_req.adapterVersion
        library_version = build_adapter_req.libraryVersion

        unit = async_api_request.unidad.lower().replace(" ", "-")
        domain = async_api_request.dominio.lower().replace(" ", "-")

        try:
            # Pasar los tópicos completos con payloadOperacion y propiedades
            # Siempre pasar topics_data para poder generar esquemas si no se descargan
            topics_with_data = {
                'topics': topics,
                'topics_data': async_api_request.topicos  # Siempre pasar datos completos
            }
            
            if async_api_request.tipoAsyncApi == AsyncApiType.PRODUCER:
                producer(AdapterRequest(unit, domain, topics_with_data, offline, jdk, lang, spring, suffix, adapter_version, library_version))
            else:
                consumer(AdapterRequest(unit, domain, topics_with_data, offline, jdk, lang, spring, suffix, adapter_version, library_version))
        except Exception as e:
            import traceback
            error_trace = traceback.format_exc()
            return make_response({
                "status": "error",
                "message": f"Error al generar adaptador {async_api_request.tipoAsyncApi.value}",
                "details": str(e),
                "trace": error_trace if payload.get("debug", False) else None
            }), 500

        try:
            # Obtener host desde la request actual
            if request and hasattr(request, 'host'):
                host = request.host
            elif request and hasattr(request, 'headers') and 'Host' in request.headers:
                host = request.headers['Host']
            else:
                host = "localhost:9090"
            print(f"🌐 Host detectado: {host}")
            link_download = generate_installers(unit, domain, async_api_request.tipoAsyncApi, adapter_version=adapter_version, host=host)
            print(f"🔗 URL de descarga generada: {link_download}")
        except Exception as e:
            return make_response({
                "status": "error",
                "message": "Error al generar instalador",
                "details": str(e)
            }), 500
        
        return make_response({
            "status": "success",
            "link_download": link_download,
        }), 200