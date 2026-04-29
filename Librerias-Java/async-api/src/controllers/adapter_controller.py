from flask import Blueprint, make_response, request
from pydantic import ValidationError

from ..build_adapter import producer, consumer
from ..build_adapter.model.adapter_request import AdapterRequest
from ..dto import AsyncApiRequest, AsyncApiType
from ..dto.async_api import BuildAdapterRequest
from ..event_environment import generate_environment
from ..installer_tool import generate_installers
from ..services.async_api_service import AsyncApiService
from ..constants import topic_name_template
from ..utils.templates import full_topic_name_template

adapter_blueprint = Blueprint("adapter_blueprint", __name__)


class AdapterController:
    @staticmethod
    @adapter_blueprint.route('/generate-adapter', methods=['POST'])
    def generate_adapter():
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
            generate_environment(yml_str, True, environment=envrionment, offline=offline)
        except Exception as e:
            return make_response({
                "status": "error",
                "message": "Error al generar environment",
                "details": str(e)
            }), 500

        try:
            if async_api_request.tipoAsyncApi == AsyncApiType.PRODUCER:
                topics = [f"{topic_name_template(async_api_request, topic)}" for topic in  async_api_request.topicos]
            else:
                # Para consumer, usar unit, domain y version de cada tópico
                topics = [f"{full_topic_name_template(topic.unit, topic.domain, topic.version, topic.nombre, topic.accion.value)}" for topic in  async_api_request.topicos]
        except Exception as e:
            return make_response({
                "status": "error",
                "message": "Error al construir nombres de tópicos",
                "details": str(e)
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
            if async_api_request.tipoAsyncApi == AsyncApiType.PRODUCER:
                producer(AdapterRequest(unit, domain, topics, offline, jdk, lang, spring, suffix, adapter_version, library_version))
            else:
                consumer(AdapterRequest(unit, domain, topics, offline, jdk, lang, spring, suffix, adapter_version, library_version))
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
            link_download = generate_installers(unit, domain, async_api_request.tipoAsyncApi, adapter_version=adapter_version)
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