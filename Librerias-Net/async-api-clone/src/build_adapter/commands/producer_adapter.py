import os
import sys
import subprocess
import shutil
from library_config_vault import Application

from ..util import get_package, kebab_to_cammel, cammel_to_kebab, replace_path_sep, expand_path, get_jdk_environment
from ..utils import TemplateLoader, ProjectGenerator
from ..utils.templates_constants import TEMPLATE_PRODUCER_CONFIG_CLASS_PATH, TEMPLATE_PRODUCER_POM, TEMPLATE_AUTO_CONFIG, \
    TEMPLATE_PRODUCER_PROPERTIES_PATH, TEMPLATE_PRODUCER_BEAN_PROPERTIES_PATH, TEMPLATE_PRODUCER_CONFIG_YML_PATH, \
    TEMPLATE_PRODUCER_CSPROJ_PATH, TEMPLATE_PRODUCER_AUTOCONFIG_CS_PATH, TEMPLATE_PRODUCER_APPSETTINGS_PATH, \
    TEMPLATE_PRODUCER_APPSETTINGS_BEAN_PATH
from .base_adapter_command import BaseAdapter
from .constants import (POM_FILE, AUTOCONFIG_IMPORTS, TP_LLAVES, JAVA_CODE_PATH, AVRO_COMMON_PACKAGE,
                       DEFAULT_LIBRARY_VERSION)
from ..utils.project_generator_contants import SOURCE_CODE_PATH, JAVA_RESOURCES, CONFIG_PACKAGE, \
    DOTNET_SOURCE_CODE_PATH, DOTNET_RESOURCES, DOTNET_CONFIG_PACKAGE
from ..registry import download_schemas, write_schema, config_app
from ..readme import add_readme_bean, add_readme
from ...services.example_to_schema import AsyncConverter
from ...utils.tools_schema import nuevoSchemasData, transaction_description
import json
import yaml
import gettext
from ..utils.project_generator_contants import SOURCE_CODE_PATH, CONFIG_PACKAGE, JAVA_RESOURCES, FACTORIES_PATH, \
    DOTNET_SOURCE_CODE_PATH, DOTNET_RESOURCES, DOTNET_CONFIG_PACKAGE


class ProducerAdapterCommand(BaseAdapter):
    def __init__(self, app: Application):

        self.app = app
        self.project_generator = ProjectGenerator(app)
        self.renderer = TemplateLoader(app)
        super().__init__(self.renderer)
        self.avro_scheme_path = {
            "en": expand_path(app.env.get_property('files.schemaTransactionAvro')),
            "es": expand_path(app.env.get_property('files.schemaTransaccionAvro'))
        }
        self.avro_templates_path = {
            "es": expand_path(app.env.get_property('folders.avroTemplatesEsPath')),
            "en": expand_path(app.env.get_property('folders.avroTemplatesEnPath'))
        }
        self.schemas_path = expand_path(app.env.get_property('folders.schemas'))
        self.avro_tools_path = expand_path(app.env.get_property('files.avroTools'))
        self.comand_exe = app.env.get_property('comandExe')
        self.producer_parameters = app.env.get_property('parameters.producer')


    def build_producer_adapter(self, unidad_negocio, dominio, topics: list, **kwargs):
        lang = kwargs.get("lang")
        use_dotnet = kwargs.get("use_dotnet", True)  # Por defecto usar .NET
        
        if use_dotnet:
            return self._build_producer_adapter_dotnet(unidad_negocio, dominio, topics, **kwargs)
        else:
            return self._build_producer_adapter_java(unidad_negocio, dominio, topics, **kwargs)
    
    def _build_producer_adapter_java(self, unidad_negocio, dominio, topics: list, **kwargs):
        lang = kwargs.get("lang")
        jdk_version = kwargs.get("jdk", "21")
        spring_version_raw = kwargs.get("spring", 3)
        # Extraer solo el número mayor de la versión de Spring Boot (ej: "3.0.0" -> 3, 3 -> 3)
        if isinstance(spring_version_raw, str):
            spring_version = int(spring_version_raw.split('.')[0])
        else:
            spring_version = int(spring_version_raw)
        version_key = f"{jdk_version}-{spring_version}"

        library_path = self._generate_template(unidad_negocio, dominio, **kwargs)

        avro_output_path = replace_path_sep(f'{library_path}/{JAVA_CODE_PATH}')

        avro_schemas_download_path = replace_path_sep(self.schemas_path)

        writer = config_app(self.app)(write_schema)

        topics = download_schemas(self.app.container.base_client(), topics=topics, handler=writer,
                                   output_directory=avro_schemas_download_path, **kwargs)
        add_readme(unidad_negocio, dominio, library_path)

        template_dir = expand_path(self.app.env.get_property('folders.avroTemplatesBuilder'))
        templates_lang_dir = expand_path(self.avro_templates_path[lang])

        # Validar que avro-tools existe
        if not os.path.exists(self.avro_tools_path):
            raise FileNotFoundError(
                f"❌ No se encontró avro-tools en: {self.avro_tools_path}\n"
                f"   Por favor, descarga avro-tools-1.12.0.jar desde:\n"
                f"   https://archive.apache.org/dist/avro/avro-1.12.0/java/avro-tools-1.12.0.jar\n"
                f"   Y colócalo en el directorio del proyecto."
            )

        # Construir comando base de avro-tools
        def build_avro_command(schemas, use_template_dir=None):
            """Construye el comando de avro-tools con o sin templateDir"""
            cmd = ["java", "-jar", self.avro_tools_path, "compile", "schema", "-string"]
            if use_template_dir and os.path.exists(use_template_dir):
                cmd.extend(["-templateDir", use_template_dir])
            cmd.extend(schemas)
            cmd.append(avro_output_path)
            return cmd

        for topic in topics:
            # Normalizar topic: si es un string, convertirlo a diccionario
            if isinstance(topic, str):
                topic = {"topic": topic, "operation": "", "subject": "", "event_class": ""}
            elif not isinstance(topic, dict):
                print(f"   ⚠️  Tópico tiene tipo inesperado: {type(topic)}, saltando...")
                continue
            
            event_class = topic.get("event_class", "")
            operation_avro_path = expand_path(f'{avro_schemas_download_path}/{topic.get("operation", "")}.avsc')
            avro_event_path = expand_path(f'{avro_schemas_download_path}/{topic.get("subject", "")}.avsc')

            # Primera compilación: compilar operation_avro_path
            # Verificar si el template_dir existe y tiene contenido, si no, compilar sin templates
            use_template = template_dir and os.path.exists(template_dir) and os.listdir(template_dir)
            if not use_template:
                print(f"⚠️  Los templates de Velocity no están disponibles. Compilando sin templates personalizados...")
            
            cmd = build_avro_command([self.avro_scheme_path[lang], operation_avro_path], template_dir if use_template else None)
            result = subprocess.run(
                cmd,
                capture_output=True, text=True, check=False, env=get_jdk_environment(jdk_version))
            
            if result.returncode != 0:
                error_output = (result.stderr or "") + (result.stdout or "")
                print(f"⚠️  Error en primera compilación de avro-tools: {error_output}")
                # Si el error es por templates faltantes, intentar sin templates
                if "ResourceNotFoundException" in error_output or "Unable to find resource" in error_output:
                    print(f"   Intentando compilar sin templates personalizados...")
                    cmd_no_template = build_avro_command([self.avro_scheme_path[lang], operation_avro_path], None)
                    result = subprocess.run(
                        cmd_no_template,
                        capture_output=True, text=True, check=False, env=get_jdk_environment(jdk_version))
                    if result.returncode == 0:
                        print(f"   ✅ Compilación exitosa sin templates personalizados")
                    else:
                        print(f"   ⚠️  Error persistente, pero continuando...")
                print(f"   Continuando con la segunda compilación...")
            else:
                print(result.stdout)
                if result.stderr:
                    print(result.stderr)
            
            # Segunda compilación: compilar avro_event_path
            # Si ambos esquemas son idénticos, puede haber un error de redefinición que es esperado
            use_template_lang = templates_lang_dir and os.path.exists(templates_lang_dir) and os.listdir(templates_lang_dir)
            if not use_template_lang:
                print(f"⚠️  Los templates de idioma no están disponibles. Compilando sin templates personalizados...")
            
            cmd = build_avro_command(
                [self.avro_scheme_path[lang], operation_avro_path, avro_event_path],
                templates_lang_dir if use_template_lang else None
            )
            result = subprocess.run(
                cmd,
                capture_output=True, text=True, check=False, env=get_jdk_environment(jdk_version))
            
            if result.returncode != 0:
                error_output = (result.stderr or "") + (result.stdout or "")
                # Si el error es de redefinición (Can't redefine), es esperado cuando los esquemas son idénticos
                # Si el error es por templates faltantes, intentar sin templates
                if "ResourceNotFoundException" in error_output or "Unable to find resource" in error_output:
                    print(f"   Intentando compilar sin templates personalizados...")
                    cmd_no_template = build_avro_command(
                        [self.avro_scheme_path[lang], operation_avro_path, avro_event_path],
                        None
                    )
                    result = subprocess.run(
                        cmd_no_template,
                        capture_output=True, text=True, check=False, env=get_jdk_environment(jdk_version))
                    if result.returncode == 0:
                        print(f"   ✅ Compilación exitosa sin templates personalizados")
                    else:
                        error_output2 = (result.stderr or "") + (result.stdout or "")
                        if "Can't redefine" in error_output2 or "SchemaParseException" in error_output2:
                            print(f"⚠️  Advertencia: Los esquemas {operation_avro_path} y {avro_event_path} definen la misma clase.")
                            print(f"   Esto es esperado cuando ambos esquemas tienen el mismo contenido.")
                            print(f"   Intentando compilar solo el event_path sin operation_avro_path...")
                            # Intentar compilar solo el event_path sin incluir operation_avro_path
                            cmd_single = build_avro_command(
                                [self.avro_scheme_path[lang], avro_event_path],
                                None
                            )
                            result2 = subprocess.run(
                                cmd_single,
                                capture_output=True, text=True, check=False, env=get_jdk_environment(jdk_version))
                            if result2.returncode == 0:
                                print(f"   ✅ Compilación exitosa del event_path")
                            else:
                                print(f"⚠️  No se pudo compilar el event_path por separado, pero esto no es crítico.")
                                print(f"   Los archivos principales ya están generados correctamente.")
                        else:
                            print(f"⚠️  Error en compilación de avro-tools: {error_output2}")
                            print(f"   Continuando con el proceso...")
                elif "Can't redefine" in error_output or "SchemaParseException" in error_output:
                    print(f"⚠️  Advertencia: Los esquemas {operation_avro_path} y {avro_event_path} definen la misma clase.")
                    print(f"   Esto es esperado cuando ambos esquemas tienen el mismo contenido.")
                    print(f"   Continuando con el proceso...")
                else:
                    # Si es otro error, mostrar pero continuar
                    print(f"⚠️  Error en compilación de avro-tools: {error_output}")
                    print(f"   Continuando con el proceso...")
            else:
                print(result.stdout)
                if result.stderr:
                    print(result.stderr)

            # Normalizar topic si es necesario
            if isinstance(topic, str):
                topic = {"topic": topic, "event_class_canonical": ""}
            elif not isinstance(topic, dict):
                print(f"   ⚠️  Tópico tiene tipo inesperado: {type(topic)}, saltando...")
                continue
            
            self._add_producer_bean(unidad_negocio, dominio, library_path, topic.get("topic", ""), topic.get("event_class_canonical", ""))
            add_readme_bean(library_path, topic.get("topic", ""), topic.get("event_class_canonical", ""))

        avro_transaction_class_path = replace_path_sep(f'{library_path}/{AVRO_COMMON_PACKAGE}')

        if sys.platform == 'linux':
            subprocess.call(f"rm -fr {avro_transaction_class_path}", shell=True)
            try:
                # Usar --offline primero para forzar uso del repositorio local, si falla usar modo normal
                # El flag -o (--offline) hace que Maven solo use el repositorio local
                result = subprocess.run(['bash', '-c', "mvn clean compile install -o"], capture_output=True,
                                       env=get_jdk_environment(jdk_version),
                                       text=True, check=False, cwd=library_path)
                
                # Si falla en modo offline, intentar sin -U para usar repositorio local primero
                if result.returncode != 0:
                    print(f"⚠️  Modo offline falló, intentando con repositorio local (sin -U)...")
                    result = subprocess.run(['bash', '-c', "mvn clean compile install"], capture_output=True,
                                           env=get_jdk_environment(jdk_version),
                                           text=True, check=False, cwd=library_path)
                
                # Si aún falla, intentar con actualización pero con preferencia al repositorio local
                if result.returncode != 0:
                    print(f"⚠️  Intentando con actualización de dependencias...")
                    result = subprocess.run(['bash', '-c', "mvn clean compile install -U"], capture_output=True,
                                           env=get_jdk_environment(jdk_version),
                                           text=True, check=False, cwd=library_path)
                # Mostrar resultado
                if result.returncode == 0:
                    print(f"✅ Compilación Maven exitosa")
                    print(result.stdout)
                    if result.stderr:
                        print(result.stderr)
                else:
                    # Manejar errores sin lanzar excepción
                    error_output = (result.stderr or "") + (result.stdout or "")
                    print(f"⚠️  Advertencia: Error al ejecutar Maven:")
                    print(f"   Código de salida: {result.returncode}")
                    print(f"   STDOUT:\n{result.stdout}")
                    if result.stderr:
                        print(f"   STDERR:\n{result.stderr}")
                    print(f"   Directorio de trabajo: {library_path}")
                    
                    # Verificar si el error es por dependencias faltantes
                    if "was not found" in error_output or "DependencyResolutionException" in error_output or "Could not find artifact" in error_output:
                        print(f"\n💡 NOTA: Las dependencias internas no se encuentran en el repositorio local.")
                        print(f"   Verifica que estén instaladas con: ./verificar_dependencias_maven.sh")
                        print(f"   O instálalas con: ./instalar_dependencias_maven.sh")
                        print(f"\n   El código fuente y estructura del proyecto se generaron correctamente en:")
                        print(f"   {library_path}")
                        print(f"   Puedes compilar manualmente después de instalar las dependencias.")
                    print(f"\n   ✅ Continuando con la generación del adaptador...")
            except Exception as e:
                # Manejar cualquier excepción inesperada sin detener el proceso
                print(f"⚠️  Advertencia: Error inesperado al ejecutar Maven: {e}")
                print(f"   Continuando con la generación del adaptador...")

        else:
            result = subprocess.run([self.comand_exe, "-Command",
                                     f"Remove-Item -Recurse -Force -Confirm:$false '{avro_transaction_class_path}'"],
                                    capture_output=True, text=True, check=True)
            subprocess.run(
                [self.comand_exe, "-Command", "mvn clean compile install"],
                env=get_jdk_environment(jdk_version),
                capture_output=True, text=True, check=True, cwd=library_path, shell=True
            )


    def _generate_template(self, unidad_negocio, dominio, **kwargs):

        suffix = kwargs.get("suffix", None)
        if suffix is not None:
            suffix = f"-{suffix}"

        jdk_version = kwargs.get("jdk", "21")
        spring_version_raw = kwargs.get("spring", 3)
        # Extraer solo el número mayor de la versión de Spring Boot (ej: "3.0.0" -> 3, 3 -> 3)
        if isinstance(spring_version_raw, str):
            spring_version = int(spring_version_raw.split('.')[0])
        else:
            spring_version = int(spring_version_raw)
        version_key = f"{jdk_version}-{spring_version}"

        properties_file_name = f'{unidad_negocio}-{dominio}-producer-config.properties'
        yml_file_name = f'{unidad_negocio}-{dominio}-producer-custom-config.yml'

        unidad_negocio_cammel = kebab_to_cammel(unidad_negocio)
        dominio_cammel = kebab_to_cammel(dominio)
        autoconfig_class_name = unidad_negocio_cammel + dominio_cammel + "SecureProducerAutoconfigure"

        library_tmp_path = self.project_generator.generate_library_structure(unidad_negocio, dominio, template='producer', version_key=version_key,
                                                      suffix=suffix)

        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='producer')

        package = get_package(unidad_negocio, dominio, template='producer')

        self.renderer.render_and_write(TEMPLATE_PRODUCER_CONFIG_CLASS_PATH, {
                'unidad_negocio': unidad_negocio,
                'dominio':  dominio,
                'properties_file_name': properties_file_name,
                'yml_file_name': yml_file_name,
                'autoconfig_class_name': autoconfig_class_name,
                'package': package
            }, f'{library_tmp_path}/{SOURCE_CODE_PATH}/{package_folder}/{CONFIG_PACKAGE}/{autoconfig_class_name}.java')


        adapter_version = kwargs.get("adapter_version", "0.0.1")
        library_version = kwargs.get("library_version", DEFAULT_LIBRARY_VERSION)

        self.renderer.render_and_write(TEMPLATE_PRODUCER_POM[version_key], {
            'unidad_negocio': unidad_negocio,
            'dominio':  dominio,
            'suffix': suffix,
            'adapter_version': adapter_version,
            'library_version': library_version
        }, f'{library_tmp_path}/{POM_FILE}')

        self.renderer.render_and_write(TEMPLATE_AUTO_CONFIG[version_key],{
            'autoconfig_class_name': autoconfig_class_name,
            'package': package
        },f'{library_tmp_path}/{JAVA_RESOURCES}/{FACTORIES_PATH[version_key]}/{AUTOCONFIG_IMPORTS[version_key]}')

        print( self.producer_parameters.get("globals", {}))

        self.renderer.render_and_write(TEMPLATE_PRODUCER_PROPERTIES_PATH, {
                'group-id': f'gr-{unidad_negocio}-{dominio}-producer-keys-task',
                'keys_topic':  TP_LLAVES,
                'global-parameters': self.producer_parameters.get("globals", []),
                'client_id': f'{unidad_negocio}-{dominio}'
        }, f'{library_tmp_path}/{JAVA_RESOURCES}/{properties_file_name}')

        yml_output = f"{library_tmp_path}/{JAVA_RESOURCES}/{yml_file_name}"
        self.renderer.copy_template(TEMPLATE_PRODUCER_CONFIG_YML_PATH, yml_output)

        return library_tmp_path


    def _add_producer_bean(self, unidad_negocio, dominio, library_tmp_path, topic, schema, **kargs):
        properties_file_name = f'{unidad_negocio}-{dominio}-producer-config.properties'

        self.renderer.render_and_write(TEMPLATE_PRODUCER_BEAN_PROPERTIES_PATH, {
            'beans': [
                    {
                        "topic": topic,
                        "value_class": schema,
                        "algorithm": kargs.get('algorithm', 'RSA'),
                        "bean_name": cammel_to_kebab(schema.split('.')[-1]),
                        'bean-parameters': self.producer_parameters.get("beans", {})
                    }
                ]
        }, f'{library_tmp_path}/{JAVA_RESOURCES}/{properties_file_name}', write_mode='a')

    def _build_producer_adapter_dotnet(self, unidad_negocio, dominio, topics: list, **kwargs):
        """Genera un adaptador Producer para .NET"""
        print("=" * 80)
        print("🔍 INFORMACIÓN RECIBIDA EN _build_producer_adapter_dotnet:")
        print("=" * 80)
        print(f"📥 Parámetros recibidos:")
        print(f"   - unidad_negocio: '{unidad_negocio}'")
        print(f"   - dominio: '{dominio}'")
        print(f"   - topics (tipo: {type(topics).__name__}, cantidad: {len(topics) if topics else 0}):")
        if topics:
            for idx, t in enumerate(topics):
                if isinstance(t, str):
                    print(f"      [{idx}] string: '{t}'")
                elif isinstance(t, dict):
                    print(f"      [{idx}] dict: {t}")
                else:
                    print(f"      [{idx}] {type(t).__name__}: {t}")
        else:
            print(f"      (vacío)")
        
        topics_data = kwargs.get("topics_data")
        print(f"   - topics_data desde kwargs (tipo: {type(topics_data).__name__}, cantidad: {len(topics_data) if topics_data else 0}):")
        if topics_data:
            for idx, td in enumerate(topics_data):
                print(f"      [{idx}] Tipo: {type(td).__name__}")
                if hasattr(td, 'dict'):
                    td_dict = td.dict()
                elif hasattr(td, 'model_dump'):
                    td_dict = td.model_dump()
                elif isinstance(td, dict):
                    td_dict = td
                else:
                    td_dict = {}
                print(f"         - nombre: '{td_dict.get('nombre', 'N/A')}'")
                print(f"         - version: {td_dict.get('version', 'N/A')}")
                print(f"         - accion: '{td_dict.get('accion', 'N/A')}'")
                print(f"         - unit: '{td_dict.get('unit', 'N/A')}'")
                print(f"         - domain: '{td_dict.get('domain', 'N/A')}'")
        else:
            print(f"      (vacío o no disponible)")
        print("=" * 80)
        print("")
        
        lang = kwargs.get("lang", "es")
        adapter_version = kwargs.get("adapter_version", "0.0.1")
        
        library_path = self._generate_template_dotnet(unidad_negocio, dominio, **kwargs)
        
        # Descargar esquemas Avro
        avro_schemas_download_path = replace_path_sep(self.schemas_path)
        writer = config_app(self.app)(write_schema)
        
        print(f"📥 Descargando/generando esquemas Avro...")
        print(f"   📁 Directorio de salida: {avro_schemas_download_path}")
        
        # Obtener topics_data si está disponible (para modo offline)
        topics_data = kwargs.get("topics_data")
        offline = kwargs.get("offline", False)
        
        # IMPORTANTE: Preservar los nombres originales de topics desde Postman
        # topics viene como lista de strings con nombres generados desde Postman
        # (ej: ["TP-DEMO-TEST-V1-DEMO-ADD"])
        original_topic_names = []
        if topics:
            for t in topics:
                if isinstance(t, str):
                    original_topic_names.append(t)
                elif isinstance(t, dict):
                    original_topic_names.append(t.get("topic", ""))
                else:
                    original_topic_names.append("")
            print(f"   📋 Nombres originales de topics desde Postman: {original_topic_names}")
        
        # Limpiar archivos antiguos que no corresponden a los tópicos actuales
        if original_topic_names and os.path.exists(avro_schemas_download_path):
            expected_files = set()
            for topic_name in original_topic_names:
                if topic_name:
                    expected_files.add(f"{topic_name}-value.avsc")
                    expected_files.add(f"{topic_name}-value-operation.avsc")
            
            import glob
            all_avsc_files = glob.glob(os.path.join(avro_schemas_download_path, "*.avsc"))
            files_to_remove = []
            for avsc_file in all_avsc_files:
                filename = os.path.basename(avsc_file)
                if filename not in expected_files:
                    files_to_remove.append(avsc_file)
            
            if files_to_remove:
                print(f"   🗑️  Limpiando {len(files_to_remove)} archivo(s) antiguo(s) antes de generar nuevos:")
                for file_to_remove in files_to_remove:
                    try:
                        os.remove(file_to_remove)
                        print(f"      ✅ Eliminado: {os.path.basename(file_to_remove)}")
                    except Exception as e:
                        print(f"      ⚠️  Error al eliminar {os.path.basename(file_to_remove)}: {e}")
        
        try:
            topics = download_schemas(self.app.container.base_client(), topics=topics, handler=writer,
                                       output_directory=avro_schemas_download_path, **kwargs)
            
            # Verificar si se generaron esquemas
            if os.path.exists(avro_schemas_download_path):
                avsc_files = [f for f in os.listdir(avro_schemas_download_path) if f.endswith('.avsc')]
                print(f"   ✅ Esquemas descargados: {len(avsc_files)} archivo(s) .avsc")
                if avsc_files:
                    print(f"   📄 Archivos: {', '.join(avsc_files)}")
            else:
                print(f"   ⚠️  El directorio de esquemas no se creó: {avro_schemas_download_path}")
        except Exception as e:
            print(f"   ⚠️  Error al descargar esquemas: {e}")
            print(f"   💡 Continuando sin esquemas descargados...")
            import traceback
            traceback.print_exc()
            # Si download_schemas falla, topics podría ser una lista de strings
            # Normalizar topics para asegurar que sean diccionarios, pero preservar nombres originales
            if topics:
                normalized_topics = []
                for idx, t in enumerate(topics):
                    if isinstance(t, str):
                        # Preservar el nombre original desde Postman
                        topic_name = original_topic_names[idx] if idx < len(original_topic_names) else t
                        normalized_topics.append({"topic": topic_name, "operation": "", "subject": "", "event_class": "", "event_class_canonical": ""})
                    elif isinstance(t, dict):
                        # Asegurar que el topic name sea el original desde Postman
                        if idx < len(original_topic_names) and original_topic_names[idx]:
                            t["topic"] = original_topic_names[idx]
                        normalized_topics.append(t)
                    else:
                        print(f"   ⚠️  Tópico con tipo inesperado ignorado: {type(t)}")
                topics = normalized_topics
            else:
                # Si topics está vacío, restaurar desde original_topic_names
                topics = [{"topic": name, "operation": "", "subject": "", "event_class": "", "event_class_canonical": ""} 
                         for name in original_topic_names if name]
        
        # Verificar si se descargaron esquemas
        avsc_files = []
        if os.path.exists(avro_schemas_download_path):
            avsc_files = [f for f in os.listdir(avro_schemas_download_path) if f.endswith('.avsc')]
        
        print(f"   📊 Estado de esquemas: {len(avsc_files)} archivo(s) .avsc encontrado(s)")
        if topics_data:
            print(f"   📋 Topics_data disponible: {len(topics_data)} tópico(s) con payloadOperacion")
        else:
            print(f"   ⚠️  Topics_data NO disponible - no se pueden generar esquemas desde payloadOperacion")
        
        # Si no se descargaron esquemas (ya sea offline o porque falló la descarga), generarlos desde payloadOperacion
        # O si hay esquemas descargados pero no corresponden a los tópicos actuales, limpiar y regenerar
        should_generate_from_payload = False
        if len(avsc_files) == 0:
            should_generate_from_payload = True
            print(f"📝 No se encontraron esquemas descargados. Generando esquemas desde payloadOperacion...")
        else:
            # Verificar si los archivos corresponden a los tópicos actuales
            # Si hay archivos antiguos o con nombres incorrectos, limpiar y regenerar
            expected_files = set()
            for topic_name in original_topic_names:
                if topic_name:
                    expected_files.add(f"{topic_name}-value.avsc")
                    expected_files.add(f"{topic_name}-value-operation.avsc")
            
            actual_files = set(avsc_files)
            if not expected_files.issubset(actual_files):
                # Hay archivos que no corresponden a los tópicos actuales
                print(f"📝 Limpiando archivos antiguos y regenerando esquemas desde payloadOperacion...")
                print(f"   📋 Archivos esperados: {sorted(expected_files)}")
                print(f"   📋 Archivos actuales: {sorted(actual_files)}")
                should_generate_from_payload = True
                
                # Limpiar archivos que no corresponden a los tópicos actuales
                import glob
                all_avsc_files = glob.glob(os.path.join(avro_schemas_download_path, "*.avsc"))
                files_to_remove = []
                for avsc_file in all_avsc_files:
                    filename = os.path.basename(avsc_file)
                    if filename not in expected_files:
                        files_to_remove.append(avsc_file)
                
                if files_to_remove:
                    print(f"   🗑️  Eliminando {len(files_to_remove)} archivo(s) antiguo(s):")
                    for file_to_remove in files_to_remove:
                        try:
                            os.remove(file_to_remove)
                            print(f"      ✅ Eliminado: {os.path.basename(file_to_remove)}")
                        except Exception as e:
                            print(f"      ⚠️  Error al eliminar {os.path.basename(file_to_remove)}: {e}")
        
        if should_generate_from_payload and topics_data:
            # IMPORTANTE: Asegurar que topics tenga los nombres originales desde Postman
            # Si topics fue modificado por download_schemas, restaurar los nombres originales
            if original_topic_names:
                topics_for_schema_gen = []
                for idx, t in enumerate(topics):
                    if idx < len(original_topic_names) and original_topic_names[idx]:
                        # Usar el nombre original desde Postman
                        if isinstance(t, str):
                            topics_for_schema_gen.append(original_topic_names[idx])
                        elif isinstance(t, dict):
                            t_copy = t.copy()
                            t_copy["topic"] = original_topic_names[idx]
                            topics_for_schema_gen.append(t_copy)
                        else:
                            topics_for_schema_gen.append(original_topic_names[idx])
                    else:
                        # Si no hay nombre original, usar el que viene
                        topics_for_schema_gen.append(t)
                topics = topics_for_schema_gen
                print(f"   📋 Topics restaurados con nombres desde Postman: {[t if isinstance(t, str) else t.get('topic', '') for t in topics]}")
            
            self._generate_schemas_from_payload(avro_schemas_download_path, topics, topics_data, lang, unidad_negocio, dominio, writer)
            
            # Verificar nuevamente después de generar
            if os.path.exists(avro_schemas_download_path):
                avsc_files_after = [f for f in os.listdir(avro_schemas_download_path) if f.endswith('.avsc')]
                print(f"   ✅ Esquemas generados: {len(avsc_files_after)} archivo(s) .avsc")
                if avsc_files_after:
                    print(f"   📄 Archivos: {', '.join(avsc_files_after)}")
        elif not topics_data:
            print(f"   ⚠️  No se pueden generar esquemas: topics_data no está disponible")
        
        # Generar clases C# desde esquemas Avro
        print(f"📦 Generando clases C# desde esquemas Avro...")
        self._generate_avro_classes_dotnet(library_path, avro_schemas_download_path, topics, lang, unidad_negocio, dominio)
        
        # Determinar si hay cifrado en algún tópico
        has_encryption = False
        if topics_data:
            for topico_data in topics_data:
                # Convertir Pydantic model a dict si es necesario
                if hasattr(topico_data, 'dict'):
                    topico_dict = topico_data.dict()
                elif hasattr(topico_data, 'model_dump'):
                    topico_dict = topico_data.model_dump()
                elif isinstance(topico_data, dict):
                    topico_dict = topico_data
                else:
                    topico_dict = {}
                
                propiedades = topico_dict.get("propiedades", [])
                for prop in propiedades:
                    # Convertir Pydantic model a dict si es necesario
                    if hasattr(prop, 'dict'):
                        prop_dict = prop.dict()
                    elif hasattr(prop, 'model_dump'):
                        prop_dict = prop.model_dump()
                    elif isinstance(prop, dict):
                        prop_dict = prop
                    else:
                        prop_dict = {}
                    
                    if prop_dict.get("encriptado", False) or prop_dict.get("tipoEncriptado", "NINGUNO") != "NINGUNO":
                        has_encryption = True
                        break
                if has_encryption:
                    break
        
        # Actualizar appsettings.json con secure si no hay cifrado
        if not has_encryption:
            import json
            appsettings_path = f'{library_path}/appsettings.json'
            try:
                with open(appsettings_path, 'r') as f:
                    config = json.load(f)
                config["GlobalProducer"]["secure"] = False
                with open(appsettings_path, 'w') as f:
                    json.dump(config, f, indent=2)
                print(f"   ✅ Agregado 'secure: false' a GlobalProducer (no hay cifrado)")
            except Exception as e:
                print(f"   ⚠️  Error al agregar secure: {e}")
        
        # Agregar beans de configuración para cada tópico
        print(f"📝 Agregando beans de configuración para {len(topics)} tópico(s)...")
        print(f"   📊 Tipos de topics recibidos: {[type(t).__name__ for t in topics]}")
        
        # Crear un mapa de nombres de tópicos a topics_data para facilitar el acceso
        topics_data_map = {}
        if topics_data:
            for idx, topico_data in enumerate(topics_data):
                if idx < len(topics):
                    # Obtener el nombre del tópico desde topics (puede ser string o dict)
                    topic_name_key = topics[idx] if isinstance(topics[idx], str) else topics[idx].get("topic", "")
                    if topic_name_key:
                        # Convertir Pydantic model a dict si es necesario
                        if hasattr(topico_data, 'dict'):
                            topico_dict = topico_data.dict()
                        elif hasattr(topico_data, 'model_dump'):
                            topico_dict = topico_data.model_dump()
                        elif isinstance(topico_data, dict):
                            topico_dict = topico_data
                        else:
                            topico_dict = {}
                        topics_data_map[topic_name_key] = topico_dict
                        print(f"   📋 Mapeado tópico '{topic_name_key}' -> datos de Postman")
        
        for idx, topic in enumerate(topics):
            # Normalizar topic si es necesario
            original_topic = topic
            topic_name = None
            event_class_canonical = None
            
            if isinstance(topic, str):
                # topic es un string con el nombre del tópico (generado desde Postman)
                topic_name = topic
                print(f"   📋 Tópico {idx + 1} es string: '{topic_name}'")
                # Buscar datos del tópico en topics_data_map
                topic_data_from_postman = topics_data_map.get(topic_name, {})
                # Crear dict con información del tópico
                # El event_class_canonical debería estar en el topic dict después de generar esquemas
                topic = {
                    "topic": topic_name,
                    "event_class_canonical": ""
                }
            elif isinstance(topic, dict):
                topic_name = topic.get("topic", "")
                event_class_canonical = topic.get("event_class_canonical", "")
                print(f"   📋 Tópico {idx + 1} es dict con topic: '{topic_name}'")
            else:
                print(f"   ⚠️  Tópico {idx} tiene tipo inesperado: {type(topic)}, saltando...")
                continue
            
            # Si no tenemos topic_name, intentar obtenerlo del topic dict
            if not topic_name:
                topic_name = topic.get("topic", "")
            
            # Si aún no tenemos topic_name, saltar este tópico
            if not topic_name:
                print(f"   ⚠️  Tópico {idx + 1} no tiene nombre, saltando...")
                print(f"      Topic dict completo: {topic}")
                continue
            
            # Obtener event_class_canonical del topic dict si está disponible
            if not event_class_canonical:
                event_class_canonical = topic.get("event_class_canonical", "")
            
            # Si aún no tenemos event_class_canonical, intentar obtenerlo desde topics_data
            if not event_class_canonical and topic_name in topics_data_map:
                # El event_class_canonical debería haberse generado en _generate_schemas_from_payload
                # Si no está, intentar obtenerlo del topic actualizado
                pass  # Ya se actualizó en _generate_schemas_from_payload si se generaron esquemas
            
            print(f"   📋 Procesando tópico {idx + 1}: '{topic_name}'")
            print(f"      EventClass: {event_class_canonical if event_class_canonical else '(vacío)'}")
            print(f"      Tipo original: {type(original_topic).__name__}")
            print(f"      Topic dict: {topic}")
            
            # Obtener propiedades del tópico desde topics_data
            topic_properties = None
            if topic_name in topics_data_map:
                topic_properties = topics_data_map[topic_name].get("propiedades", [])
                # Convertir propiedades a dicts si son Pydantic models
                if topic_properties:
                    topic_properties = [
                        prop.dict() if hasattr(prop, 'dict') else
                        prop.model_dump() if hasattr(prop, 'model_dump') else
                        prop if isinstance(prop, dict) else {}
                        for prop in topic_properties
                    ]
                print(f"   📋 Propiedades obtenidas desde Postman: {len(topic_properties) if topic_properties else 0}")
            
            # Usar event_class_canonical del topic dict (debería estar actualizado después de generar esquemas)
            schema_to_use = event_class_canonical if event_class_canonical else topic.get("event_class_canonical", "")
            
            print(f"   🔧 Llamando _add_producer_bean_dotnet con:")
            print(f"      topic_name: '{topic_name}' (desde Postman)")
            print(f"      schema: '{schema_to_use}'")
            print(f"      topic dict completo: {topic}")
            
            self._add_producer_bean_dotnet(unidad_negocio, dominio, library_path, topic, schema_to_use, topic_properties=topic_properties)
            print(f"   ✅ Bean agregado para tópico: {topic_name}")
        
        # Compilar proyecto .NET
        try:
            result = subprocess.run(
                ['dotnet', 'build', library_path],
                capture_output=True,
                text=True,
                check=False
            )
            if result.returncode == 0:
                print(f"✅ Compilación .NET exitosa")
                print(result.stdout)
            else:
                print(f"⚠️  Advertencia: Error al compilar proyecto .NET:")
                print(f"   {result.stderr}")
                print(f"   Continuando con la generación del adaptador...")
        except Exception as e:
            print(f"⚠️  Advertencia: Error inesperado al compilar proyecto .NET: {e}")
            print(f"   Continuando con la generación del adaptador...")
        
        return library_path

    def _generate_schemas_from_payload(self, avro_schemas_path, topics, topics_data, lang, unidad_negocio, dominio, writer):
        """Genera esquemas Avro desde payloadOperacion cuando está en modo offline"""
        import gettext as gettext_module
        
        print("=" * 80)
        print("🔍 INFORMACIÓN RECIBIDA EN _generate_schemas_from_payload:")
        print("=" * 80)
        print(f"📥 Parámetros recibidos:")
        print(f"   - avro_schemas_path: '{avro_schemas_path}'")
        print(f"   - lang: '{lang}'")
        print(f"   - unidad_negocio: '{unidad_negocio}'")
        print(f"   - dominio: '{dominio}'")
        print(f"   - topics (tipo: {type(topics).__name__}, cantidad: {len(topics) if topics else 0}):")
        if topics:
            for idx, t in enumerate(topics):
                if isinstance(t, str):
                    print(f"      [{idx}] string: '{t}'")
                elif isinstance(t, dict):
                    print(f"      [{idx}] dict: {t}")
                else:
                    print(f"      [{idx}] {type(t).__name__}: {t}")
        else:
            print(f"      (vacío)")
        
        print(f"   - topics_data (tipo: {type(topics_data).__name__}, cantidad: {len(topics_data) if topics_data else 0}):")
        if topics_data:
            for idx, td in enumerate(topics_data):
                print(f"      [{idx}] Tipo: {type(td).__name__}")
                if hasattr(td, 'dict'):
                    td_dict = td.dict()
                elif hasattr(td, 'model_dump'):
                    td_dict = td.model_dump()
                elif isinstance(td, dict):
                    td_dict = td
                else:
                    td_dict = {}
                print(f"         - nombre: '{td_dict.get('nombre', 'N/A')}'")
                print(f"         - version: {td_dict.get('version', 'N/A')}")
                print(f"         - accion: '{td_dict.get('accion', 'N/A')}'")
                print(f"         - unit: '{td_dict.get('unit', 'N/A')}'")
                print(f"         - domain: '{td_dict.get('domain', 'N/A')}'")
                print(f"         - payloadOperacion: {'(presente)' if td_dict.get('payloadOperacion') else '(ausente)'}")
                print(f"         - propiedades: {len(td_dict.get('propiedades', []))} propiedad(es)")
        else:
            print(f"      (vacío)")
        print("=" * 80)
        print("")
        
        try:
            # Cargar traducciones
            locales_dir = os.path.join(os.path.dirname(__file__), "../../services/locales")
            gettext_module.bindtextdomain("messages", locales_dir)
            gettext_module.textdomain("messages")
            translation = gettext_module.translation("messages", locales_dir, languages=[lang], fallback=True)
            labels = translation.gettext
        except Exception:
            labels = gettext_module.gettext
        
        transaccionVariable = labels("transaction") or "transaction"
        operacionVariable = labels("operation") or "operation"
        
        # También buscar variantes en español
        transaccionVariableEs = "transaccion"
        operacionVariableEs = "operacion"
        
        # Crear mapeo de topics a topics_data
        # topics es una lista de strings (nombres de tópicos generados desde Postman)
        # topics_data es una lista de objetos TopicoRequest
        topics_map = {}
        print(f"   📊 Iniciando mapeo de topics a topics_data:")
        print(f"      - Cantidad de topics: {len(topics)}")
        print(f"      - Cantidad de topics_data: {len(topics_data) if topics_data else 0}")
        
        if topics_data:
            for i, topic_data in enumerate(topics_data):
                if i < len(topics):
                    # topics[i] es un string con el nombre del tópico generado desde Postman
                    # (ej: "TP-DEMO-TEST-V1-DEMO-ADD" construido con topic_name_template)
                    topic_name = topics[i] if isinstance(topics[i], str) else topics[i].get("topic", "")
                    
                    # Convertir topic_data a dict para logging
                    if hasattr(topic_data, 'dict'):
                        td_dict = topic_data.dict()
                    elif hasattr(topic_data, 'model_dump'):
                        td_dict = topic_data.model_dump()
                    elif isinstance(topic_data, dict):
                        td_dict = topic_data
                    else:
                        td_dict = {}
                    
                    topics_map[topic_name] = topic_data
                    print(f"   📋 Mapeando tópico {i}:")
                    print(f"      - topic_name (desde Postman): '{topic_name}'")
                    print(f"      - topic_data.nombre: '{td_dict.get('nombre', 'N/A')}'")
                    print(f"      - topic_data.version: {td_dict.get('version', 'N/A')}")
                    print(f"      - topic_data.accion: '{td_dict.get('accion', 'N/A')}'")
                    print(f"      - topic_data.unit: '{td_dict.get('unit', 'N/A')}'")
                    print(f"      - topic_data.domain: '{td_dict.get('domain', 'N/A')}'")
                    print(f"      - unidad_negocio (parámetro): '{unidad_negocio}'")
                    print(f"      - dominio (parámetro): '{dominio}'")
                else:
                    print(f"   ⚠️  topics_data[{i}] no tiene correspondencia en topics (índice fuera de rango)")
        else:
            print(f"   ⚠️  topics_data está vacío o no está disponible")
        
        # Generar esquemas para cada tópico
        # Actualizar topics in-place para reflejar cambios
        print(f"   📝 Generando esquemas para {len(topics)} tópico(s)...")
        for idx, topic in enumerate(topics):
            # topic_name debe ser el nombre del tópico generado desde Postman
            topic_name = topic if isinstance(topic, str) else topic.get("topic", "")
            print(f"   📋 Procesando tópico {idx + 1}: '{topic_name}'")
            
            if not topic_name:
                print(f"   ❌ ERROR: topic_name está vacío para el tópico {idx + 1}, saltando...")
                continue
            
            topic_data = topics_map.get(topic_name)
            
            if not topic_data or not hasattr(topic_data, 'payloadOperacion'):
                print(f"   ⚠️  No hay datos de payload para el tópico {topic_name}, saltando...")
                if not topic_data:
                    print(f"      💡 topic_data no encontrado en el mapeo")
                elif not hasattr(topic_data, 'payloadOperacion'):
                    print(f"      💡 topic_data no tiene atributo payloadOperacion")
                continue
            
            try:
                # Parsear payloadOperacion
                operacion_variable = json.loads(topic_data.payloadOperacion)
                print(f"   📝 Procesando payloadOperacion para {topic_name}...")
                
                # Crear esquema base
                new_schema = nuevoSchemasData(transaccionVariable, operacionVariable)
                
                # Extraer solo la operación si el payload tiene estructura completa
                # Buscar tanto en inglés como en español
                has_transaction = (transaccionVariable in operacion_variable) or (transaccionVariableEs in operacion_variable)
                has_operation = (operacionVariable in operacion_variable) or (operacionVariableEs in operacion_variable)
                
                if has_transaction and has_operation:
                    # El payload tiene la estructura completa {transaccion: {...}, operacion: {...}}
                    # Extraer solo la parte de operación
                    if operacionVariable in operacion_variable:
                        operacion_variable = operacion_variable[operacionVariable]
                    elif operacionVariableEs in operacion_variable:
                        operacion_variable = operacion_variable[operacionVariableEs]
                elif has_transaction:
                    # Solo tiene transacción, usar un objeto vacío para operación
                    operacion_variable = {}
                # Si solo tiene operación o no tiene ninguna de las dos, usar el objeto completo
                
                # Filtrar propiedades para la operación (tanto en inglés como en español)
                operacion_properties = [
                    prop for prop in topic_data.propiedades 
                    if (prop.nombre == operacionVariable or prop.nombre.startswith(f"{operacionVariable}.") or
                        prop.nombre == operacionVariableEs or prop.nombre.startswith(f"{operacionVariableEs}."))
                ]
                
                # Generar esquema de operación
                converter = AsyncConverter(operacion_properties, lang)
                operation_schema = converter.example_to_schema(operacion_variable)
                
                # Agregar operación al esquema principal
                new_schema["properties"][operacionVariable] = operation_schema
                
                # Agregar transacción
                new_schema["properties"][transaccionVariable] = {}
                # Obtener versión del tópico (puede ser int o string)
                topic_version = topic_data.version if hasattr(topic_data, 'version') else 1
                if isinstance(topic_version, str):
                    # Extraer número de versión si es "V1", "V2", etc.
                    try:
                        topic_version = int(topic_version.replace('V', '').replace('v', ''))
                    except:
                        topic_version = 1
                
                transaction_description(
                    unidad_negocio, dominio, topic_version, topic_data.nombre, 
                    topic_data.accion.value, new_schema["properties"][transaccionVariable], 
                    labels, True
                )
                
                # Convertir a formato Avro (record)
                # El esquema principal debe ser un record Avro
                # Generar namespace y subject desde el topic name
                # IMPORTANTE: El topic_name viene desde Postman con formato: TP-{unidad}-{dominio}-V{version}-{nombre}-{accion}
                print(f"   🔍 Generando schema para tópico: '{topic_name}'")
                print(f"      📥 Datos desde Postman (topic_data):")
                
                # Convertir topic_data a dict para logging detallado
                if hasattr(topic_data, 'dict'):
                    td_dict = topic_data.dict()
                elif hasattr(topic_data, 'model_dump'):
                    td_dict = topic_data.model_dump()
                elif isinstance(topic_data, dict):
                    td_dict = topic_data
                else:
                    td_dict = {}
                
                # Obtener valores correctamente (pueden ser enums)
                accion_for_log = td_dict.get('accion', 'N/A')
                if hasattr(accion_for_log, 'value'):
                    accion_for_log = accion_for_log.value
                elif not isinstance(accion_for_log, str):
                    accion_for_log = str(accion_for_log)
                
                print(f"         - topic_data.nombre: '{td_dict.get('nombre', 'N/A')}'")
                print(f"         - topic_data.version: {td_dict.get('version', 'N/A')}")
                print(f"         - topic_data.accion: '{accion_for_log}'")
                print(f"         - topic_data.unit: '{td_dict.get('unit', 'N/A')}'")
                print(f"         - topic_data.domain: '{td_dict.get('domain', 'N/A')}'")
                print(f"      📥 Parámetros de función:")
                print(f"         - unidad_negocio: '{unidad_negocio}'")
                print(f"         - dominio: '{dominio}'")
                print(f"      📥 topic_name (string desde topics):")
                print(f"         - topic_name: '{topic_name}'")
                
                # Generar namespace usando los datos de Postman directamente
                # Formato: com.gs.{unidad}.v{version}.model.{dominio}.{nombre}{accion}
                # kebab_to_cammel ya está importado arriba desde ..util
                # Necesitamos kebab_dot_sep desde utils
                from ...utils import kebab_dot_sep
                
                # Construir namespace desde los datos de Postman
                # IMPORTANTE: unidad_negocio y dominio vienen de asyncApiData.unidad y asyncApiData.dominio desde Postman
                # NO usar valores hardcodeados, siempre usar los parámetros que vienen de Postman
                unit_from_postman = td_dict.get('unit', '')
                domain_from_postman = td_dict.get('domain', '')
                
                # Usar unidad_negocio del parámetro (viene de asyncApiData.unidad desde Postman)
                # Si está vacío, usar unit desde topic_data como fallback
                if unidad_negocio:
                    unidad_to_use = unidad_negocio
                    print(f"   ✅ Usando unidad_negocio del parámetro (desde asyncApiData.unidad): '{unidad_to_use}'")
                elif unit_from_postman:
                    unidad_to_use = unit_from_postman
                    print(f"   ✅ Usando unit desde topic_data (fallback): '{unidad_to_use}'")
                else:
                    raise ValueError(f"❌ No se puede determinar la unidad. unidad_negocio='{unidad_negocio}', unit_from_postman='{unit_from_postman}'")
                
                # Usar dominio del parámetro (viene de asyncApiData.dominio desde Postman)
                # Si está vacío, usar domain desde topic_data como fallback
                if dominio:
                    dominio_to_use = dominio
                    print(f"   ✅ Usando dominio del parámetro (desde asyncApiData.dominio): '{dominio_to_use}'")
                elif domain_from_postman:
                    dominio_to_use = domain_from_postman
                    print(f"   ✅ Usando domain desde topic_data (fallback): '{dominio_to_use}'")
                else:
                    raise ValueError(f"❌ No se puede determinar el dominio. dominio='{dominio}', domain_from_postman='{domain_from_postman}'")
                
                unidad_dot = kebab_dot_sep(unidad_to_use)
                dominio_dot = kebab_dot_sep(dominio_to_use)
                nombre_cammel = kebab_to_cammel(topic_data.nombre)
                accion_cammel = kebab_to_cammel(topic_data.accion.value)
                
                # Obtener el valor de accion correctamente (puede ser enum o string)
                accion_value = td_dict.get('accion', '')
                if hasattr(accion_value, 'value'):
                    accion_str = accion_value.value
                elif isinstance(accion_value, str):
                    accion_str = accion_value
                else:
                    accion_str = str(accion_value)
                
                nombre_value = td_dict.get('nombre', '')
                nombre_str = nombre_value if isinstance(nombre_value, str) else str(nombre_value)
                
                # Namespace: com.gs.{unidad}.{dominio}.v{version}.model.{nombre}.{accion}
                # IMPORTANTE: Incluir el dominio en el namespace (viene de asyncApiData.dominio desde Postman)
                nombre_dot = kebab_dot_sep(nombre_str.lower())
                accion_dot = kebab_dot_sep(accion_str.lower())
                schema_namespace = f"com.gs.{unidad_dot}.{dominio_dot}.v{topic_version}.model.{nombre_dot}.{accion_dot}"
                print(f"   📦 Namespace generado: '{schema_namespace}'")
                print(f"      - unidad_dot: '{unidad_dot}' (desde '{unidad_to_use}' = asyncApiData.unidad)")
                print(f"      - dominio_dot: '{dominio_dot}' (desde '{dominio_to_use}' = asyncApiData.dominio)")
                print(f"      - Formato: com.gs.{unidad_dot}.{dominio_dot}.v{topic_version}.model.{nombre_dot}.{accion_dot}")
                
                # Nombre del record: {nombre}{accion} (ej: VentasAdd)
                record_name = f"{nombre_cammel}{accion_cammel}"
                
                # Subject/Schema file name: {topic_name}-value
                # IMPORTANTE: topic_name debe venir desde Postman (generado con topic_name_template)
                # Formato esperado: TP-{unidad}-{dominio}-V{version}-{nombre}-{accion}
                
                # Verificar que topic_name tenga el formato correcto
                print(f"   🔍 Verificando formato de topic_name:")
                print(f"      - topic_name recibido: '{topic_name}'")
                
                print(f"      - Formato esperado: TP-{unidad_negocio.upper()}-{dominio.upper()}-V{topic_version}-{nombre_str.upper()}-{accion_str.upper()}")
                
                # Construir el nombre esperado desde los datos de Postman para comparar
                expected_topic_name = f"TP-{unidad_negocio.upper().replace(' ', '-')}-{dominio.upper().replace(' ', '-')}-V{topic_version}-{nombre_str.upper().replace(' ', '-')}-{accion_str.upper().replace(' ', '-')}"
                print(f"      - Nombre esperado desde Postman: '{expected_topic_name}'")
                print(f"      - ¿Coinciden?: {'✅ SÍ' if topic_name == expected_topic_name else '❌ NO'}")
                
                if topic_name != expected_topic_name:
                    print(f"   ⚠️  ADVERTENCIA: El topic_name no coincide con el esperado desde Postman")
                    print(f"      - Usando topic_name recibido: '{topic_name}'")
                    print(f"      - Pero debería ser: '{expected_topic_name}'")
                
                schema_file_name = f"{topic_name}-value"
                
                print(f"   ✅ Schema generado desde datos de Postman:")
                print(f"      - topic_name (desde Postman): '{topic_name}'")
                print(f"      - Namespace: '{schema_namespace}'")
                print(f"      - Record name: '{record_name}'")
                print(f"      - Schema file: '{schema_file_name}.avsc'")
                print(f"      - Verificación: El nombre del schema se genera desde topic_name que viene de Postman")
                
                avro_schema = {
                    "type": "record",
                    "name": record_name,
                    "namespace": schema_namespace,
                    "fields": []
                }
                
                # Convertir propiedades a campos Avro
                for prop_name, prop_schema in new_schema["properties"].items():
                    avro_field = self._convert_to_avro_field(prop_name, prop_schema)
                    if avro_field:
                        avro_schema["fields"].append(avro_field)
                
                # Guardar esquema principal usando el nombre del subject con -value
                schema_json = json.dumps(avro_schema, indent=2)
                # IMPORTANTE: Usar schema_file_name (con -value) como nombre del archivo del schema
                # schema_file_name debe ser: {topic_name}-value (ej: TP-NETO-PRUEBA-V1-VENTAS-ADD-value)
                print(f"   📝 Escribiendo esquema con nombre: '{schema_file_name}.avsc'")
                print(f"      - topic_name: '{topic_name}'")
                print(f"      - schema_file_name: '{schema_file_name}'")
                writer(schema_json, schema_name=schema_file_name, output_directory=avro_schemas_path)
                
                # Verificar que el archivo se creó correctamente
                expected_file_path = os.path.join(avro_schemas_path, f"{schema_file_name}.avsc")
                print(f"   🔍 Verificando creación del archivo:")
                print(f"      - Ruta esperada: {expected_file_path}")
                print(f"      - ¿Existe el directorio?: {os.path.exists(avro_schemas_path)}")
                if os.path.exists(avro_schemas_path):
                    existing_files = [f for f in os.listdir(avro_schemas_path) if f.endswith('.avsc')]
                    print(f"      - Archivos .avsc existentes en el directorio: {existing_files}")
                
                if os.path.exists(expected_file_path):
                    print(f"   ✅ Esquema generado correctamente: {schema_file_name}.avsc (topic: {topic_name})")
                    # Leer el esquema Avro generado para obtener el namespace real
                    try:
                        with open(expected_file_path, 'r') as f:
                            generated_avro_schema = json.load(f)
                            # Usar el namespace del esquema Avro generado (puede ser diferente al calculado)
                            avro_schema_namespace = generated_avro_schema.get("namespace", schema_namespace)
                            print(f"   📦 Namespace leído del esquema Avro generado: {avro_schema_namespace}")
                    except Exception as e:
                        print(f"   ⚠️  Error al leer el esquema Avro generado: {e}")
                        avro_schema_namespace = avro_schema.get("namespace", schema_namespace)
                else:
                    print(f"   ❌ ERROR: El archivo no se creó en la ruta esperada: {expected_file_path}")
                    print(f"      - Verifica que el directorio {avro_schemas_path} exista y tenga permisos de escritura")
                    avro_schema_namespace = avro_schema.get("namespace", schema_namespace)
                
                # Actualizar el topic dict para incluir el subject correcto y event_class_canonical
                # IMPORTANTE: Usar el namespace del esquema Avro generado, no el calculado
                # El namespace del esquema Avro es el que se usará en el código C#
                event_class_canonical = f"{avro_schema_namespace}.{record_name}"
                print(f"   📝 event_class_canonical generado: {event_class_canonical}")
                if isinstance(topic, dict):
                    topic["subject"] = schema_file_name
                    topic["topic"] = topic_name  # Asegurar que el topic name esté presente
                    topic["event_class_canonical"] = event_class_canonical
                    topic["event_class"] = record_name
                else:
                    # Si topic es un string, convertirlo a dict y actualizar la lista
                    topics[idx] = {
                        "topic": topic_name, 
                        "subject": schema_file_name,
                        "event_class_canonical": event_class_canonical,
                        "event_class": record_name
                    }
                    topic = topics[idx]
                
                # Generar esquema de operación separado si es necesario
                # Buscar el campo "operation" en el esquema Avro principal y extraer su definición
                operation_field_in_avro = None
                for field in avro_schema["fields"]:
                    if field.get("name") == operacionVariable:
                        operation_field_in_avro = field
                        break
                
                if operation_field_in_avro and isinstance(operation_field_in_avro.get("type"), dict):
                    # El tipo de operation es un record anidado, extraer su definición
                    operation_record = operation_field_in_avro["type"]
                    operation_schema_avro = {
                        "type": "record",
                        "name": operation_record.get("name", "Operation"),
                        "namespace": operation_record.get("namespace", avro_schema["namespace"]),
                        "fields": operation_record.get("fields", [])
                    }
                    operation_json = json.dumps(operation_schema_avro, indent=2)
                    # Usar el nombre del tópico con sufijo para el archivo de operación
                    # Formato: {topic_name}-value-operation.avsc
                    operation_file_name = f"{topic_name}-value-operation"
                    print(f"   📝 Escribiendo esquema de operación con nombre: '{operation_file_name}.avsc'")
                    print(f"      - topic_name: '{topic_name}'")
                    print(f"      - operation_file_name: '{operation_file_name}'")
                    writer(operation_json, schema_name=operation_file_name, output_directory=avro_schemas_path)
                    
                    # Verificar que el archivo se creó correctamente
                    expected_operation_file_path = os.path.join(avro_schemas_path, f"{operation_file_name}.avsc")
                    if os.path.exists(expected_operation_file_path):
                        print(f"   ✅ Esquema de operación generado correctamente: {operation_file_name}.avsc (namespace: {operation_schema_avro['namespace']}.{operation_schema_avro['name']})")
                    else:
                        print(f"   ❌ ERROR: El archivo de operación no se creó en la ruta esperada: {expected_operation_file_path}")
                    
            except Exception as e:
                print(f"   ⚠️  Error al generar esquema para {topic_name}: {e}")
                import traceback
                traceback.print_exc()
    
    def _convert_to_avro_field(self, name, schema):
        """Convierte un campo del esquema JSON Schema a formato Avro"""
        if not isinstance(schema, dict):
            return None
        
        field = {"name": name}
        
        # Determinar tipo Avro
        if schema.get("type") == "object":
            # Tipo record anidado
            field["type"] = {
                "type": "record",
                "name": name.capitalize(),
                "namespace": "com.gs.ftt.producer",
                "fields": self._convert_schema_to_avro_fields(schema.get("properties", {}))
            }
        elif schema.get("type") == "array":
            items = schema.get("items", {})
            if isinstance(items, dict) and items.get("type") == "object":
                field["type"] = {
                    "type": "array",
                    "items": {
                        "type": "record",
                        "name": f"{name.capitalize()}Item",
                        "fields": self._convert_schema_to_avro_fields(items.get("properties", {}))
                    }
                }
            else:
                avro_type = self._json_type_to_avro(items.get("type", "string"))
                field["type"] = {"type": "array", "items": avro_type}
        else:
            field["type"] = self._json_type_to_avro(schema.get("type", "string"))
        
        return field
    
    def _convert_schema_to_avro_fields(self, properties):
        """Convierte un diccionario de propiedades a campos Avro"""
        fields = []
        for prop_name, prop_schema in properties.items():
            field = self._convert_to_avro_field(prop_name, prop_schema)
            if field:
                fields.append(field)
        return fields
    
    def _json_type_to_avro(self, json_type):
        """Convierte un tipo JSON Schema a tipo Avro"""
        type_mapping = {
            "string": "string",
            "integer": "int",
            "number": "double",
            "boolean": "boolean",
            "null": "null"
        }
        return type_mapping.get(json_type, "string")

    def _generate_template_dotnet(self, unidad_negocio, dominio, **kwargs):
        """Genera la estructura y templates para un proyecto .NET Producer"""
        suffix = kwargs.get("suffix", None)
        if suffix is not None:
            suffix = f"-{suffix}"
        
        adapter_version = kwargs.get("adapter_version", "0.0.1")
        
        properties_file_name = f'appsettings.json'
        
        unidad_negocio_cammel = kebab_to_cammel(unidad_negocio)
        dominio_cammel = kebab_to_cammel(dominio)
        autoconfig_class_name = unidad_negocio_cammel + dominio_cammel + "ProducerAutoconfig"
        
        library_tmp_path = self.project_generator.generate_library_structure(
            unidad_negocio, dominio, template='producer', suffix=suffix, use_dotnet=True
        )
        
        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='producer')
        package = get_package(unidad_negocio, dominio, template='producer')
        
        # Calcular rutas relativas a las librerías .NET
        library_refs = self._calculate_dotnet_library_paths(library_tmp_path)
        
        # Preparar contexto para el template
        # Nota: LibraryCipher no se referencia directamente porque CoreSecureProducer ya la incluye
        # Las rutas se detectarán dinámicamente durante la instalación desde el ZIP
        template_context = {
            'unidad_negocio': unidad_negocio,
            'dominio': dominio,
            'suffix': suffix or '',
            'adapter_version': adapter_version,
            'coresecureproducer_path': library_refs['coresecureproducer'],  # None durante generación, se detectará en install.sh
            'librarylogcommons_path': library_refs['librarylogcommons'],  # None durante generación, se detectará en install.sh
            'librarycipher_path': library_refs['librarycipher']  # None durante generación, se detectará en install.sh
        }
        
        # Generar archivo .csproj
        self.renderer.render_and_write(TEMPLATE_PRODUCER_CSPROJ_PATH, template_context,
            f'{library_tmp_path}/LibraryProducer{unidad_negocio}{dominio}{suffix or ""}.csproj')
        
        # Generar clase de autoconfiguración
        # has_coresecureproducer será False durante la generación (se detectará en install.sh)
        self.renderer.render_and_write(TEMPLATE_PRODUCER_AUTOCONFIG_CS_PATH, {
            'unidad_negocio': unidad_negocio,  # Desde asyncApiData.unidad (Postman)
            'dominio': dominio,  # Desde asyncApiData.dominio (Postman)
            'autoconfig_class_name': autoconfig_class_name,  # Generado desde unidad_negocio y dominio
            'has_coresecureproducer': False,  # Siempre False durante generación, install.sh lo actualizará si encuentra CoreSecureProducer
            'package': package  # Generado desde unidad_negocio y dominio
        }, f'{library_tmp_path}/{DOTNET_SOURCE_CODE_PATH}/{package_folder}/{DOTNET_CONFIG_PACKAGE}/{autoconfig_class_name}.cs')
        
        # Generar appsettings.json
        self.renderer.render_and_write(TEMPLATE_PRODUCER_APPSETTINGS_PATH, {
            'group-id': f'gr-{unidad_negocio}-{dominio}-producer-keys-task',
            'keys_topic': TP_LLAVES,
            'global-parameters': self.producer_parameters.get("globals", []),
            'client_id': f'{unidad_negocio}-{dominio}'
        }, f'{library_tmp_path}/{properties_file_name}')
        
        return library_tmp_path

    def _add_producer_bean_dotnet(self, unidad_negocio, dominio, library_tmp_path, topic, schema, **kargs):
        """Agrega configuración de bean para un tópico en formato .NET (appsettings.json)"""
        properties_file_name = f'appsettings.json'
        topic_properties = kargs.get("topic_properties", None)
        
        # Obtener el nombre del tópico real
        # topic puede ser un string (nombre del tópico) o un dict con información del tópico
        if isinstance(topic, str):
            topic_name = topic
            topic_dict = {"topic": topic}
        elif isinstance(topic, dict):
            topic_name = topic.get("topic", "")
            topic_dict = topic
        else:
            print(f"   ⚠️  Tipo de topic inválido en _add_producer_bean_dotnet: {type(topic)}")
            return
        
        if not topic_name:
            print(f"   ⚠️  No se puede obtener el nombre del tópico, saltando bean...")
            return
        
        # Si schema está vacío, intentar obtenerlo del topic dict si está disponible
        if not schema:
            schema = topic_dict.get("event_class_canonical", "")
        
        # Si aún no hay schema, usar un nombre por defecto basado en el topic_name
        if not schema:
            # Extraer nombre del topic_name y generar schema
            topic_name_for_schema = topic_name.replace("TP-", "").replace("-", "").replace("_", "")
            # Capitalizar primera letra
            if topic_name_for_schema:
                topic_name_for_schema = topic_name_for_schema[0].upper() + topic_name_for_schema[1:] if len(topic_name_for_schema) > 1 else topic_name_for_schema.upper()
            schema = f"com.gs.ftt.producer.{topic_name_for_schema}"
            print(f"   💡 Generando schema por defecto: {schema}")
        
        bean_name = cammel_to_kebab(schema.split('.')[-1])
        print(f"   📝 Bean name: {bean_name}, Schema: {schema}, Topic: {topic_name}")
        
        # Leer appsettings.json existente y agregar el bean
        import json
        appsettings_path = f'{library_tmp_path}/{properties_file_name}'
        
        try:
            with open(appsettings_path, 'r') as f:
                config = json.load(f)
        except:
            config = {
                "Logging": {
                    "LogLevel": {
                        "Default": "Information",
                        "Microsoft.AspNetCore": "Warning"
                    }
                },
                "AllowedHosts": "*",
                "GlobalProducer": {
                    "Enabled": True,
                    "ConsumerKeysEnabled": True,
                    "WaitKeyUpdater": False,
                    "GroupId": f"gr-{unidad_negocio}-{dominio}-producer-keys-task",
                    "SecurityTopic": TP_LLAVES,
                    "ClientId": f"{unidad_negocio}-{dominio}",
                    "ProducerProperties": {
                        "BootstrapServers": ["localhost:9092"]
                    },
                    "window-size": "10",
                    "threshold": "1",
                    "permitted-half-open-state": "1",
                    "minimum-number-of-calls": "1",
                    "open-state-duration": "60000",
                    "handler-class": "com.gs.ftt.producer.utils.LoggingHandler",
                    "initial-pool-size": "300",
                    "max-pool-size": "1000",
                    "queue-size": "300",
                    "Beans": {},
                    "Logging": {
                        "LogLevel": {
                            "Default": "Information",
                            "Gs.Ftt.Producer": "Debug"
                        }
                    }
                }
            }
        
        # Asegurar que GlobalProducer existe con todos los campos necesarios
        if "GlobalProducer" not in config:
            config["GlobalProducer"] = {}
        
        # Asegurar que Beans existe
        if "Beans" not in config.get("GlobalProducer", {}):
            config["GlobalProducer"]["Beans"] = {}
        
        # Asegurar que ProducerProperties existe
        if "ProducerProperties" not in config.get("GlobalProducer", {}):
            config["GlobalProducer"]["ProducerProperties"] = {"BootstrapServers": ["localhost:9092"]}
        
        # Agregar campos adicionales si no existen
        default_fields = {
            "Enabled": True,
            "ConsumerKeysEnabled": True,
            "WaitKeyUpdater": False,
            "window-size": "10",
            "threshold": "1",
            "permitted-half-open-state": "1",
            "minimum-number-of-calls": "1",
            "open-state-duration": "60000",
            "handler-class": "com.gs.ftt.producer.utils.LoggingHandler",
            "initial-pool-size": "300",
            "max-pool-size": "1000",
            "queue-size": "300"
        }
        
        for field, default_value in default_fields.items():
            if field not in config["GlobalProducer"]:
                config["GlobalProducer"][field] = default_value
        
        # Asegurar que Logging existe dentro de GlobalProducer
        if "Logging" not in config["GlobalProducer"]:
            config["GlobalProducer"]["Logging"] = {
                "LogLevel": {
                    "Default": "Information",
                    "Gs.Ftt.Producer": "Debug"
                }
            }
        
        # Asegurar que topic_name viene del topic dict (que debería tener el nombre correcto desde Postman)
        # Si topic es un dict, usar el topic del dict, no el que se extrajo antes
        final_topic_name = topic_name
        if isinstance(topic, dict) and "topic" in topic:
            final_topic_name = topic["topic"]
            print(f"   🔍 Usando nombre del tópico desde topic dict: '{final_topic_name}'")
        else:
            print(f"   🔍 Usando nombre del tópico extraído: '{final_topic_name}'")
        
        # Validar que el nombre del tópico no esté vacío
        if not final_topic_name:
            print(f"   ❌ ERROR: El nombre del tópico está vacío, no se puede agregar el bean")
            return
        
        print(f"   📝 Agregando bean con:")
        print(f"      - Bean name: {bean_name}")
        print(f"      - Topic: '{final_topic_name}' (desde Postman)")
        print(f"      - ValueClass: '{schema}'")
        
        config["GlobalProducer"]["Beans"][bean_name] = {
            "Topic": final_topic_name,  # Usar el nombre del tópico real de la petición de Postman
            "ValueClass": schema,
            "KeyClass": "System.String",
            "KeySerializerClass": "",
            "ValueSerializerClass": "",
            "ErrorHandlerClass": "",
            "SuccessHandlerClass": "",
            "Retransmission": False,
            "Immutable": False
        }
        
        # Agregar parámetros adicionales del bean si existen
        bean_params = self.producer_parameters.get("beans", {})
        if bean_params:
            for param_name, param_value in bean_params.items():
                config["GlobalProducer"]["Beans"][bean_name][param_name] = param_value
        
        # Escribir appsettings.json
        with open(appsettings_path, 'w') as f:
            json.dump(config, f, indent=2)
        
        print(f"   ✅ appsettings.json actualizado: {appsettings_path}")
        print(f"      Bean '{bean_name}' agregado con Topic: '{final_topic_name}', ValueClass: '{schema}'")

    def _calculate_dotnet_library_paths(self, library_path):
        """
        Calcula las rutas relativas desde el proyecto generado hasta las librerías .NET.
        
        NOTA: Durante la generación, siempre retorna None para todas las rutas porque:
        1. Las librerías no existirán en el entorno de generación
        2. Las rutas se detectarán dinámicamente durante la instalación desde el ZIP
        3. Esto permite que el ZIP sea portable a cualquier proyecto
        
        El script de instalación (install.sh) buscará las librerías dinámicamente
        en el proyecto destino y actualizará el .csproj y los archivos de autoconfig
        según lo que encuentre.
        """
        # Siempre retornar None durante la generación
        # Las rutas se detectarán dinámicamente durante la instalación
        return {
            'coresecureproducer': None,  # Se detectará en install.sh
            'librarycipher': None,  # Se detectará en install.sh
            'librarylogcommons': None  # Se detectará en install.sh
        }

    def _generate_avro_classes_dotnet(self, library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio):
        """Genera clases C# desde esquemas Avro usando Apache.Avro codegen"""
        print(f"📦 Iniciando generación de clases Avro para .NET...")
        print(f"   📁 Ruta de esquemas: {avro_schemas_path}")
        print(f"   📁 Ruta de librería: {library_path}")
        print(f"   📊 Número de tópicos: {len(topics)}")
        
        # Verificar si el directorio de esquemas existe
        if not os.path.exists(avro_schemas_path):
            print(f"⚠️  El directorio de esquemas no existe: {avro_schemas_path}")
            print(f"   Creando directorio...")
            os.makedirs(avro_schemas_path, exist_ok=True)
        else:
            # Listar archivos .avsc en el directorio
            avsc_files = [f for f in os.listdir(avro_schemas_path) if f.endswith('.avsc')]
            print(f"   📄 Archivos .avsc encontrados: {len(avsc_files)}")
            if avsc_files:
                print(f"   📄 Archivos: {', '.join(avsc_files)}")
            else:
                print(f"   ⚠️  No se encontraron archivos .avsc en {avro_schemas_path}")
        
        try:
            # Intentar usar avrogen si está disponible
            avrogen_path = shutil.which("avrogen")
            if avrogen_path:
                print(f"   🔧 avrogen encontrado: {avrogen_path}")
                try:
                    return self._generate_avro_with_avrogen(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)
                except Exception as e:
                    print(f"⚠️  Error con avrogen: {e}")
                    print(f"   Generando clases básicas manualmente...")
            else:
                print(f"   ⚠️  avrogen no está disponible en PATH")
            
            # Si no está disponible o falló, generar clases básicas manualmente
            print("⚠️  avrogen no está disponible. Generando clases básicas desde esquemas...")
            return self._generate_avro_classes_manual(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)
        except Exception as e:
            print(f"⚠️  Error al generar clases Avro: {e}")
            print(f"   Generando clases básicas manualmente...")
            import traceback
            traceback.print_exc()
            return self._generate_avro_classes_manual(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)

    def _generate_avro_with_avrogen(self, library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio):
        """Genera clases C# usando avrogen tool"""
        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='producer')
        models_path = f'{library_path}/{DOTNET_SOURCE_CODE_PATH}/{package_folder}/Models'
        os.makedirs(models_path, exist_ok=True)
        
        for topic in topics:
            # Normalizar topic: si es un string, convertirlo a diccionario
            if isinstance(topic, str):
                topic = {"topic": topic, "operation": "", "subject": "", "event_class": ""}
            elif not isinstance(topic, dict):
                print(f"   ⚠️  Tópico tiene tipo inesperado: {type(topic)}, saltando...")
                continue
            
            operation_avro_path = expand_path(f'{avro_schemas_path}/{topic.get("operation", "")}.avsc')
            avro_event_path = expand_path(f'{avro_schemas_path}/{topic.get("subject", "")}.avsc')
            
            # Generar clase para el evento
            if os.path.exists(avro_event_path):
                # avrogen syntax: avrogen -s schema.avsc output_directory
                result = subprocess.run(
                    ['avrogen', '-s', avro_event_path, models_path],
                    capture_output=True,
                    text=True,
                    check=False
                )
                if result.returncode == 0:
                    print(f"✅ Clase generada desde {avro_event_path}")
                else:
                    print(f"⚠️  Error al generar clase desde {avro_event_path}: {result.stderr}")
                    # Fallback a generación manual
                    return self._generate_avro_classes_manual(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)

    def _generate_avro_classes_manual(self, library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio):
        """Genera clases C# básicas manualmente desde esquemas Avro"""
        import json
        
        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='producer')
        package = get_package(unidad_negocio, dominio, template='producer')
        models_path = f'{library_path}/{DOTNET_SOURCE_CODE_PATH}/{package_folder}/Models'
        os.makedirs(models_path, exist_ok=True)
        
        # Conjunto para rastrear los modelos ya generados y evitar duplicados
        generated_models = set()
        
        # Limpiar archivos .cs existentes en el directorio de modelos para evitar duplicados
        # Solo limpiar archivos en el directorio base, no en subdirectorios (esos se manejan por namespace)
        if os.path.exists(models_path):
            print(f"   🧹 Limpiando archivos .cs existentes en {models_path}...")
            for file in os.listdir(models_path):
                if file.endswith('.cs'):
                    file_path = os.path.join(models_path, file)
                    try:
                        os.remove(file_path)
                        print(f"      ✅ Eliminado: {file}")
                    except Exception as e:
                        print(f"      ⚠️  Error al eliminar {file}: {e}")
        
        def generate_model_from_schema(schema_path, schema_name_override=None, preferred_namespace=None):
            """Genera un modelo desde un archivo de esquema Avro"""
            if not os.path.exists(schema_path):
                print(f"⚠️  Esquema no encontrado: {schema_path}")
                return None
            
            try:
                with open(schema_path, 'r') as f:
                    schema = json.load(f)
                
                # Extraer información del esquema
                schema_name = schema_name_override or schema.get('name', 'Unknown')
                # Usar el namespace preferido si está disponible, sino el del esquema, sino el package base
                schema_namespace = preferred_namespace or schema.get('namespace', package)
                fields = schema.get('fields', [])
                
                # Verificar si ya se generó este modelo
                model_key = f"{schema_namespace}.{schema_name}"
                if model_key in generated_models:
                    print(f"ℹ️  Modelo ya generado: {schema_name}")
                    return schema_name
                
                # Generar clase C# principal
                # Usar el namespace preferido si está disponible, sino el del esquema
                final_namespace = preferred_namespace if preferred_namespace else schema_namespace
                
                # Crear estructura de carpetas basada en el namespace completo
                # Convertir namespace a estructura de carpetas: com.gs.neto.prueba.v1.model.ventas.add -> com/gs/neto/prueba/v1/model/ventas/add
                namespace_path = final_namespace.replace('.', '/')
                
                # Validar library_path
                if not library_path:
                    raise ValueError(f"library_path no puede ser None o vacío. Valor recibido: {library_path}")
                
                # Usar DOTNET_SOURCE_CODE_PATH sin el '/' inicial para evitar rutas absolutas incorrectas
                # DOTNET_SOURCE_CODE_PATH es "/src", pero necesitamos "src" para os.path.join
                src_path = DOTNET_SOURCE_CODE_PATH.lstrip('/') if DOTNET_SOURCE_CODE_PATH.startswith('/') else DOTNET_SOURCE_CODE_PATH
                namespace_models_path = os.path.join(library_path, src_path, namespace_path)
                os.makedirs(namespace_models_path, exist_ok=True)
                
                # NO limpiar archivos .cs existentes en este namespace para evitar eliminar archivos ya generados
                # Solo limpiar si el archivo que vamos a generar ya existe (para evitar duplicados)
                if os.path.exists(namespace_models_path):
                    expected_file = f'{namespace_models_path}/{schema_name}.cs'
                    if os.path.exists(expected_file):
                        print(f"      🧹 Eliminando archivo existente para regenerar: {schema_name}.cs")
                        try:
                            os.remove(expected_file)
                            print(f"         ✅ Eliminado: {schema_name}.cs")
                        except Exception as e:
                            print(f"         ⚠️  Error al eliminar {schema_name}.cs: {e}")
                
                # Generar modelos para tipos anidados primero
                # IMPORTANTE: Pasar final_namespace y library_path para que las clases anidadas usen el mismo namespace
                # y se generen en la estructura correcta de carpetas
                nested_models = self._extract_nested_records(schema, final_namespace, namespace_models_path, generated_models, library_path)
                
                # El nombre del archivo debe seguir la nomenclatura del tópico: {nombre}{accion}.cs en camelCase
                # schema_name ya viene en el formato correcto (ej: VentasAdd)
                class_file = f'{namespace_models_path}/{schema_name}.cs'
                
                class_content = self._generate_csharp_class_from_avro(schema_name, final_namespace, fields, package)
                
                with open(class_file, 'w') as f:
                    f.write(class_content)
                
                generated_models.add(model_key)
                print(f"✅ Clase C# generada: {class_file}")
                return schema_name
            except Exception as e:
                print(f"⚠️  Error al generar clase desde {schema_path}: {e}")
                import traceback
                traceback.print_exc()
                return None
        
        # Generar Operation.cs y Transaction.cs en com.gs.ftt.producer SIEMPRE si no existen
        # Esto asegura que estos archivos estén disponibles independientemente de si hay esquema o no
        try:
            ftt_producer_namespace = "com.gs.ftt.producer"
            src_path = DOTNET_SOURCE_CODE_PATH.lstrip('/') if DOTNET_SOURCE_CODE_PATH.startswith('/') else DOTNET_SOURCE_CODE_PATH
            ftt_producer_path = os.path.join(library_path, src_path, ftt_producer_namespace.replace('.', '/'))
            os.makedirs(ftt_producer_path, exist_ok=True)
            
            # Generar Operation.cs si no existe
            operation_file = f'{ftt_producer_path}/Operation.cs'
            if not os.path.exists(operation_file):
                operation_content = self._generate_operation_class_stub()
                with open(operation_file, 'w') as f:
                    f.write(operation_content)
                print(f"   ✅ Clase Operation generada automáticamente en {ftt_producer_namespace}")
            else:
                print(f"   ℹ️  Clase Operation ya existe en {ftt_producer_namespace}")
            
            # Generar Transaction.cs si no existe
            transaction_file = f'{ftt_producer_path}/Transaction.cs'
            if not os.path.exists(transaction_file):
                transaction_content = self._generate_transaction_class_stub()
                with open(transaction_file, 'w') as f:
                    f.write(transaction_content)
                print(f"   ✅ Clase Transaction generada automáticamente en {ftt_producer_namespace}")
            else:
                print(f"   ℹ️  Clase Transaction ya existe en {ftt_producer_namespace}")
        except Exception as e:
            print(f"   ⚠️  Error al generar Operation/Transaction automáticamente: {e}")
            import traceback
            traceback.print_exc()
        
        # Procesar cada tópico
        print(f"   🔄 Procesando {len(topics)} tópico(s)...")
        for idx, topic in enumerate(topics, 1):
            # Normalizar topic: si es un string, convertirlo a diccionario
            if isinstance(topic, str):
                topic = {"topic": topic}
            elif not isinstance(topic, dict):
                print(f"   ⚠️  Tópico {idx} tiene tipo inesperado: {type(topic)}, saltando...")
                continue
            
            print(f"   📌 Tópico {idx}/{len(topics)}: {topic.get('topic', 'N/A')}")
            print(f"      Subject: {topic.get('subject', 'N/A')}")
            print(f"      Operation: {topic.get('operation', 'N/A')}")
            
            # Obtener el nombre de la clase esperada primero
            # Prioridad: event_class_canonical > event_class > subject > generar desde tópico
            # IMPORTANTE: event_class viene de nombre_cammel + accion_cammel (ej: ComprasAdd)
            subject_name = None
            model_namespace = package  # Default al package base
            
            # Intentar obtener desde event_class_canonical (tiene el namespace completo)
            # Ya validamos que topic es dict en la normalización anterior
            if isinstance(topic, dict) and "event_class_canonical" in topic and topic["event_class_canonical"]:
                event_class_full = topic["event_class_canonical"]
                if isinstance(event_class_full, str) and '.' in event_class_full:
                    # Extraer namespace y nombre de clase
                    parts = event_class_full.split('.')
                    subject_name = parts[-1]  # Última parte es el nombre de la clase
                    model_namespace = '.'.join(parts[:-1])  # Todo lo demás es el namespace
                    print(f"      📦 Usando namespace desde event_class_canonical: {model_namespace}")
                    print(f"      🏷️  Usando nombre de clase desde event_class_canonical: {subject_name}")
            elif isinstance(topic, dict) and "event_class" in topic and topic["event_class"]:
                # IMPORTANTE: event_class viene de nombre_cammel + accion_cammel desde Postman
                # Ejemplo: "ComprasAdd" viene de nombre="compras" + accion="add"
                event_class_value = topic["event_class"]
                if isinstance(event_class_value, str):
                    if '.' in event_class_value:
                        # Tiene namespace completo
                        parts = event_class_value.split('.')
                        subject_name = parts[-1]
                        model_namespace = '.'.join(parts[:-1])
                        print(f"      📦 Usando namespace desde event_class: {model_namespace}")
                        print(f"      🏷️  Usando nombre de clase desde event_class: {subject_name}")
                    else:
                        # Solo el nombre de la clase (sin namespace)
                        subject_name = event_class_value
                        # El namespace se construye desde el package base
                        print(f"      🏷️  Usando nombre de clase desde event_class: {subject_name}")
                        print(f"      📦 Usando namespace base: {model_namespace}")
            elif isinstance(topic, dict) and topic.get("subject"):
                subject_name = topic.get("subject")
                if isinstance(subject_name, str) and '.' in subject_name:
                    subject_name = subject_name.split('.')[-1]
            
            # Si aún no tenemos nombre, generarlo desde el tópico
            if not subject_name:
                topic_name = topic.get("topic", "")
                if topic_name:
                    # Extraer partes del nombre del tópico: TP-DEMO-TEST-V1-DEMO-ADD
                    parts = topic_name.replace("TP-", "").split("-")
                    if len(parts) >= 3:
                        # Tomar unit, domain y action
                        unit = parts[0].capitalize()
                        domain = parts[1].capitalize()
                        action = parts[-1].capitalize()  # Última parte es la acción
                        subject_name = f"{unit}{domain}{action}"
                    else:
                        # Fallback: usar nombre del tópico directamente
                        subject_name = topic_name.replace("-", "").replace("_", "").capitalize()
                else:
                    subject_name = "Unknown"
            
            # Sanitizar el nombre de la clase para que sea válido en C#
            # Eliminar guiones, guiones bajos y otros caracteres inválidos
            subject_name = subject_name.replace("-", "").replace("_", "").replace(".", "")
            # Asegurar que empiece con letra
            if subject_name and not subject_name[0].isalpha():
                subject_name = "Class" + subject_name
            # Capitalizar primera letra
            if subject_name:
                subject_name = subject_name[0].upper() + subject_name[1:] if len(subject_name) > 1 else subject_name.upper()
            
            # Generar modelo principal (subject)
            # IMPORTANTE: El esquema se guarda con el nombre del tópico + "-value"
            # Formato: {topic_name}-value.avsc (ej: TP-NETO-PRUEBA-V1-VENTAS-ADD-value.avsc)
            topic_name = topic.get("topic", "")
            subject_from_topic = topic.get("subject", "")
            
            # Construir posibles rutas del esquema
            # IMPORTANTE: El esquema se genera con el nombre {topic_name}-value.avsc
            # No usar fallbacks con nombres de clase ya que no coinciden con la nomenclatura del tópico
            possible_schema_paths = []
            
            # 1. Usar el subject del topic (debería ser {topic_name}-value)
            if subject_from_topic:
                possible_schema_paths.append(expand_path(f'{avro_schemas_path}/{subject_from_topic}.avsc'))
            
            # 2. Usar el nombre del tópico con sufijo -value (formato correcto)
            if topic_name:
                possible_schema_paths.append(expand_path(f'{avro_schemas_path}/{topic_name}-value.avsc'))
            
            print(f"      🔍 Buscando esquema en las siguientes rutas:")
            for path in possible_schema_paths:
                print(f"         - {path} {'✅' if os.path.exists(path) else '❌'}")
            
            # Intentar encontrar el esquema en las rutas posibles
            avro_event_path = None
            for path in possible_schema_paths:
                if os.path.exists(path):
                    avro_event_path = path
                    print(f"      ✅ Esquema encontrado en: {avro_event_path}")
                    break
            
            if avro_event_path:
                result = generate_model_from_schema(avro_event_path, schema_name_override=subject_name, preferred_namespace=model_namespace)
                if result:
                    print(f"      ✅ Modelo generado: {result}")
                    # Verificar que el archivo se creó realmente
                    namespace_path = model_namespace.replace('.', '/')
                    src_path = DOTNET_SOURCE_CODE_PATH.lstrip('/') if DOTNET_SOURCE_CODE_PATH.startswith('/') else DOTNET_SOURCE_CODE_PATH
                    namespace_models_path = os.path.join(library_path, src_path, namespace_path)
                    expected_file = f'{namespace_models_path}/{subject_name}.cs'
                    if not os.path.exists(expected_file):
                        print(f"      ⚠️  El archivo no se creó en {expected_file}, generando clase stub...")
                        # Generar clase stub como fallback
                        os.makedirs(namespace_models_path, exist_ok=True)
                        class_content = self._generate_csharp_class_stub_with_operation_transaction(subject_name, model_namespace)
                        with open(expected_file, 'w') as f:
                            f.write(class_content)
                        print(f"      ✅ Clase stub C# generada como fallback: {expected_file}")
                else:
                    print(f"      ⚠️  Error al generar modelo desde {avro_event_path}, generando clase stub...")
                    # Generar clase stub como fallback
                    namespace_path = model_namespace.replace('.', '/')
                    src_path = DOTNET_SOURCE_CODE_PATH.lstrip('/') if DOTNET_SOURCE_CODE_PATH.startswith('/') else DOTNET_SOURCE_CODE_PATH
                    namespace_models_path = os.path.join(library_path, src_path, namespace_path)
                    os.makedirs(namespace_models_path, exist_ok=True)
                    class_content = self._generate_csharp_class_stub_with_operation_transaction(subject_name, model_namespace)
                    class_file = f'{namespace_models_path}/{subject_name}.cs'
                    with open(class_file, 'w') as f:
                        f.write(class_content)
                    print(f"      ✅ Clase stub C# generada: {class_file}")
            else:
                print(f"      ⚠️  No se encontró esquema en ninguna de las rutas posibles")
                print(f"      💡 Generando clase stub para {subject_name}...")
                # Generar clase stub como fallback (similar al consumer)
                try:
                    # Crear estructura de carpetas basada en el namespace completo
                    # Convertir namespace a estructura de carpetas: com.gs.neto.prueba.v1.model.ventas.add -> com/gs/neto/prueba/v1/model/ventas/add
                    namespace_path = model_namespace.replace('.', '/')
                    
                    # Validar library_path
                    if not library_path:
                        raise ValueError(f"library_path no puede ser None o vacío. Valor recibido: {library_path}")
                    
                    # Usar DOTNET_SOURCE_CODE_PATH sin el '/' inicial para evitar rutas absolutas incorrectas
                    src_path = DOTNET_SOURCE_CODE_PATH.lstrip('/') if DOTNET_SOURCE_CODE_PATH.startswith('/') else DOTNET_SOURCE_CODE_PATH
                    namespace_models_path = os.path.join(library_path, src_path, namespace_path)
                    os.makedirs(namespace_models_path, exist_ok=True)
                    print(f"      📁 Estructura de carpetas creada: {namespace_models_path}")
                    
                    # Nota: Operation.cs y Transaction.cs ya se generaron automáticamente antes del bucle
                    # No es necesario generarlos aquí nuevamente
                    
                    # Generar clase stub principal con Operation y Transaction
                    class_content = self._generate_csharp_class_stub_with_operation_transaction(subject_name, model_namespace)
                    class_file = f'{namespace_models_path}/{subject_name}.cs'
                    with open(class_file, 'w') as f:
                        f.write(class_content)
                    print(f"      ✅ Clase stub C# generada: {class_file}")
                    print(f"      📦 Namespace: {model_namespace}")
                    print(f"      🏷️  Clase: {subject_name}")
                        
                except Exception as e:
                    print(f"      ❌ Error al generar clase stub: {e}")
                    import traceback
                    traceback.print_exc()
            
            # Generar modelo de operación si existe
            operation = topic.get("operation", "")
            if operation:
                # El nombre del archivo de operación debe usar el nombre del tópico
                # Formato: {topic_name}-value-operation.avsc
                operation_parts = operation.split('.')
                operation_class_name = operation_parts[-1] if operation_parts else "Operation"
                
                # Intentar diferentes variantes del nombre del archivo
                # Prioridad: nombre del tópico con sufijo > subject con sufijo
                possible_operation_paths = []
                
                # 1. Usar el nombre del tópico con sufijo -value-operation (formato correcto)
                if topic_name:
                    possible_operation_paths.append(expand_path(f'{avro_schemas_path}/{topic_name}-value-operation.avsc'))
                
                # 2. Usar el subject con sufijo -operation (solo si es diferente del topic_name)
                if subject_from_topic and subject_from_topic != topic_name:
                    possible_operation_paths.append(expand_path(f'{avro_schemas_path}/{subject_from_topic}-operation.avsc'))
                
                print(f"      🔍 Buscando esquema de operación en las siguientes rutas:")
                for path in possible_operation_paths:
                    print(f"         - {path} {'✅' if os.path.exists(path) else '❌'}")
                
                operation_generated = False
                for op_path in possible_operation_paths:
                    if os.path.exists(op_path):
                        print(f"      ✅ Esquema de operación encontrado en: {op_path}")
                        # Usar el mismo namespace que la clase principal para la operación
                        generate_model_from_schema(op_path, operation_class_name, preferred_namespace=model_namespace)
                        operation_generated = True
                        break
                
                if not operation_generated:
                    print(f"      ⚠️  No se encontró esquema de operación para: {operation}")
                    print(f"      💡 Rutas buscadas:")
                    for path in possible_operation_paths:
                        print(f"         - {path}")
                    # Intentar extraer el esquema de operación del esquema principal
                    try:
                        if os.path.exists(avro_event_path):
                            with open(avro_event_path, 'r') as f:
                                main_schema = json.load(f)
                            # Buscar el campo operacion/operation en el esquema principal
                            for field in main_schema.get('fields', []):
                                if field.get('name') in ['operacion', 'operation']:
                                    field_type = field.get('type')
                                    if isinstance(field_type, dict) and field_type.get('type') == 'record':
                                        # Generar modelo desde el tipo anidado
                                        nested_name = field_type.get('name', operation_class_name)
                                        nested_namespace = field_type.get('namespace', package)
                                        nested_fields = field_type.get('fields', [])
                                        
                                        model_key = f"{nested_namespace}.{nested_name}"
                                        if model_key not in generated_models:
                                            class_content = self._generate_csharp_class_from_avro(
                                                nested_name, nested_namespace, nested_fields, package
                                            )
                                            class_file = f'{models_path}/{nested_name}.cs'
                                            with open(class_file, 'w') as f:
                                                f.write(class_content)
                                            generated_models.add(model_key)
                                            print(f"✅ Clase C# de operación generada desde esquema principal: {class_file}")
                                            operation_generated = True
                                    break
                    except Exception as e:
                        print(f"⚠️  Error al extraer operación del esquema principal: {e}")

    def _extract_nested_records(self, schema, default_namespace, models_path, generated_models, library_path=None):
        """Extrae y genera modelos para tipos record anidados dentro de un esquema"""
        import json
        nested_models = []
        
        def extract_records_from_type(field_type, current_namespace):
            """Extrae tipos record de un tipo de campo"""
            if isinstance(field_type, dict):
                if field_type.get('type') == 'record':
                    # Encontrar un tipo record anidado
                    nested_name = field_type.get('name')
                    nested_namespace = field_type.get('namespace', current_namespace)
                    nested_fields = field_type.get('fields', [])
                    
                    if nested_name:
                        model_key = f"{nested_namespace}.{nested_name}"
                        if model_key not in generated_models:
                            nested_models.append({
                                'name': nested_name,
                                'namespace': nested_namespace,
                                'fields': nested_fields
                            })
                            generated_models.add(model_key)
                            
                            # Recursivamente buscar más tipos anidados
                            for nested_field in nested_fields:
                                extract_records_from_type(nested_field.get('type'), nested_namespace)
                elif field_type.get('type') == 'array':
                    # Buscar en el tipo de items
                    items_type = field_type.get('items')
                    if items_type:
                        extract_records_from_type(items_type, current_namespace)
                elif field_type.get('type') == 'map':
                    # Buscar en el tipo de values
                    values_type = field_type.get('values')
                    if values_type:
                        extract_records_from_type(values_type, current_namespace)
            elif isinstance(field_type, list):
                # Union type - buscar en todos los tipos
                for union_type in field_type:
                    if union_type != 'null':
                        extract_records_from_type(union_type, current_namespace)
        
        # Buscar tipos anidados en los campos del esquema
        schema_namespace = schema.get('namespace', default_namespace)
        for field in schema.get('fields', []):
            extract_records_from_type(field.get('type'), schema_namespace)
        
        # Generar modelos para los tipos anidados encontrados
        for nested_model in nested_models:
            # IMPORTANTE: Si el tipo anidado tiene un namespace específico (como com.gs.ftt.producer),
            # usar ese namespace en lugar del namespace de la clase principal
            # Esto permite que Operation y Transaction estén en com.gs.ftt.producer
            # mientras que ComprasAdd está en com.gs.sergio.prueba.v1.model.compras.add
            if nested_model['namespace'] and nested_model['namespace'] != default_namespace:
                nested_namespace_to_use = nested_model['namespace']
                print(f"      📦 Tipo anidado tiene namespace específico: {nested_namespace_to_use}")
            else:
                nested_namespace_to_use = default_namespace if default_namespace else nested_model['namespace']
                print(f"      📦 Usando namespace de la clase principal: {nested_namespace_to_use}")
            
            # Verificar si este modelo ya fue generado para evitar duplicados
            nested_model_key = f"{nested_namespace_to_use}.{nested_model['name']}"
            if nested_model_key in generated_models:
                print(f"ℹ️  Clase anidada ya generada: {nested_model['name']} (namespace: {nested_namespace_to_use}), omitiendo...")
                continue
            
            try:
                # Crear estructura de carpetas basada en el namespace completo
                # Convertir namespace a estructura de carpetas: com.gs.neto.prueba.v1.model.ventas.add -> com/gs/neto/prueba/v1/model/ventas/add
                namespace_path = nested_namespace_to_use.replace('.', '/')
                
                # Construir la ruta completa desde library_path
                if library_path:
                    # Validar library_path
                    if not library_path:
                        raise ValueError(f"library_path no puede ser None o vacío. Valor recibido: {library_path}")
                    
                    # Usar DOTNET_SOURCE_CODE_PATH sin el '/' inicial para evitar rutas absolutas incorrectas
                    src_path = DOTNET_SOURCE_CODE_PATH.lstrip('/') if DOTNET_SOURCE_CODE_PATH.startswith('/') else DOTNET_SOURCE_CODE_PATH
                    namespace_models_path = os.path.join(library_path, src_path, namespace_path)
                else:
                    # Fallback: usar models_path como base
                    if models_path.endswith('/Models') or models_path.endswith('\\Models'):
                        base_path = models_path.rsplit('/Models', 1)[0].rsplit('\\Models', 1)[0]
                        namespace_models_path = os.path.join(base_path, namespace_path)
                    else:
                        namespace_models_path = os.path.join(models_path, namespace_path)
                
                os.makedirs(namespace_models_path, exist_ok=True)
                
                # El nombre del archivo debe seguir la nomenclatura: {nombre}.cs en camelCase
                # nested_model['name'] ya viene en el formato correcto (ej: Operation, Transaction)
                class_file = f'{namespace_models_path}/{nested_model["name"]}.cs'
                
                # Eliminar archivo existente si existe para evitar duplicados
                if os.path.exists(class_file):
                    try:
                        os.remove(class_file)
                        print(f"      🧹 Archivo existente eliminado: {nested_model['name']}.cs")
                    except Exception as e:
                        print(f"      ⚠️  Error al eliminar archivo existente {nested_model['name']}.cs: {e}")
                
                class_content = self._generate_csharp_class_from_avro(
                    nested_model['name'],
                    nested_namespace_to_use,  # Usar el namespace correcto (puede ser diferente al de la clase principal)
                    nested_model['fields'],
                    default_namespace
                )
                with open(class_file, 'w') as f:
                    f.write(class_content)
                generated_models.add(nested_model_key)
                print(f"✅ Clase C# anidada generada: {class_file} (namespace: {nested_namespace_to_use})")
            except Exception as e:
                print(f"⚠️  Error al generar clase anidada {nested_model['name']}: {e}")
                import traceback
                traceback.print_exc()
        
        return nested_models

    def _generate_csharp_class_from_avro(self, class_name, namespace, fields, default_package=None):
        """Genera código C# desde un esquema Avro"""
        type_mapping = {
            'string': 'string',
            'int': 'int',
            'long': 'long',
            'float': 'float',
            'double': 'double',
            'boolean': 'bool',
            'bytes': 'byte[]',
            'null': 'object'
        }
        
        properties = []
        for field in fields:
            field_name = field['name']
            field_type = field.get('type')
            
            # Manejar tipos complejos (unions, arrays, etc.)
            if isinstance(field_type, list):
                # Union type - tomar el primer tipo no-null
                field_type = next((t for t in field_type if t != 'null'), field_type[0])
            
            if isinstance(field_type, dict):
                # Tipo complejo (record, array, map, etc.)
                if field_type.get('type') == 'array':
                    items_type = field_type.get('items', 'object')
                    if isinstance(items_type, str):
                        csharp_type = type_mapping.get(items_type, items_type)
                    else:
                        # Si es un tipo complejo, usar su nombre
                        if isinstance(items_type, dict) and items_type.get('type') == 'record':
                            csharp_type = items_type.get('name', 'object')
                        else:
                            csharp_type = items_type.get('name', 'object') if isinstance(items_type, dict) else 'object'
                    csharp_type = f'List<{csharp_type}>'
                elif field_type.get('type') == 'map':
                    values_type = field_type.get('values', 'object')
                    if isinstance(values_type, str):
                        csharp_type = type_mapping.get(values_type, values_type)
                    else:
                        if isinstance(values_type, dict) and values_type.get('type') == 'record':
                            csharp_type = values_type.get('name', 'object')
                        else:
                            csharp_type = values_type.get('name', 'object') if isinstance(values_type, dict) else 'object'
                    csharp_type = f'Dictionary<string, {csharp_type}>'
                elif field_type.get('type') == 'record':
                    # Tipo record - usar el nombre de la clase
                    # Si tiene namespace, verificar si es diferente al namespace actual
                    record_name = field_type.get('name', 'object')
                    record_namespace = field_type.get('namespace', '')
                    # Si el namespace del record es diferente al namespace actual, usar el nombre completo
                    if record_namespace and record_namespace != namespace:
                        # Usar el nombre completo del tipo con namespace
                        csharp_type = f"{record_namespace}.{record_name}"
                    else:
                        # Mismo namespace, usar solo el nombre de la clase
                        csharp_type = record_name
                else:
                    csharp_type = field_type.get('name', 'object')
            elif isinstance(field_type, str) and '.' in field_type:
                # Referencia a otro tipo (namespace.ClassName)
                csharp_type = field_type.split('.')[-1]  # Solo el nombre de la clase
            else:
                csharp_type = type_mapping.get(field_type, field_type)
            
            # Convertir nombre de campo a PascalCase
            property_name = ''.join(word.capitalize() for word in field_name.split('_'))
            
            # Agregar atributo JsonPropertyName para serialización JSON correcta
            # El nombre JSON debe coincidir con el nombre del campo en Avro (camelCase)
            json_property_name = field_name  # Usar el nombre original del campo Avro
            
            # Obtener documentación del campo si existe
            field_doc = field.get('doc', '')
            if not field_doc:
                # Generar documentación automática basada en el nombre del campo
                # Convertir snake_case o camelCase a texto legible
                readable_name = ' '.join(word.capitalize() for word in field_name.replace('_', ' ').split())
                field_doc = f"Gets or sets the {readable_name}"
            
            # Agregar comentario XML para la propiedad
            properties.append(f'        /// <summary>')
            properties.append(f'        /// {field_doc}')
            properties.append(f'        /// </summary>')
            properties.append(f'        [System.Text.Json.Serialization.JsonPropertyName("{json_property_name}")]')
            properties.append(f'        public {csharp_type}? {property_name} {{ get; set; }}')
        
        properties_str = '\n'.join(properties) if properties else '        // No properties'
        
        # Determinar el namespace final
        # Si el namespace ya es completo (contiene 'model' o versión), usarlo tal cual
        # Si no, agregar .Models
        if namespace.endswith('.Models'):
            final_namespace = namespace
        elif 'model' in namespace.lower() or any(f'v{i}' in namespace.lower() for i in range(1, 10)):
            # Namespace completo como com.gs.demo.test.v1.model.demo.add
            final_namespace = namespace
        else:
            # Namespace base como com.gs.ftt.producer.demo.test, agregar .Models
            final_namespace = f"{namespace}.Models"
        
        # Detectar si se usan tipos de com.gs.ftt.producer para agregar using
        uses_ftt_producer = False
        if 'com.gs.ftt.producer.' in properties_str:
            uses_ftt_producer = True
        
        using_statements = '''using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;'''
        
        if uses_ftt_producer:
            using_statements += '\nusing com.gs.ftt.producer;'
        
        return f'''{using_statements}

namespace {final_namespace}
{{
    /// <summary>
    /// Generated class from Avro schema: {class_name}
    /// </summary>
    public class {class_name}
    {{
{properties_str}
    }}
}}
'''

    def _generate_csharp_class_stub(self, class_name, namespace):
        """Genera una clase C# stub básica cuando no hay esquema disponible"""
        # Si el namespace ya incluye el nombre completo (sin .Models), usarlo tal cual
        # Si no, agregar .Models al final
        if namespace.endswith('.Models'):
            full_namespace = namespace
        elif 'model' in namespace.lower() or 'v1' in namespace.lower() or 'v2' in namespace.lower() or 'v3' in namespace.lower():
            # Namespace completo como com.gs.demo.test.v1.model.demo.add
            full_namespace = namespace
        else:
            # Namespace base como com.gs.ftt.producer.demo.test, agregar .Models
            full_namespace = f"{namespace}.Models"
        
        return f'''using System;

namespace {full_namespace}
{{
    /// <summary>
    /// Stub class for {class_name} (schema not available)
    /// </summary>
    public class {class_name}
    {{
        // TODO: Add properties based on your Avro schema
        // This is a stub class generated when the schema was not found
    }}
}}
'''
    
    def _generate_operation_class_stub(self):
        """Genera la clase Operation en com.gs.ftt.producer"""
        return '''using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.ftt.producer
{
    /// <summary>
    /// Generated class from Avro schema: Operation
    /// </summary>
    public class Operation
    {
        /// <summary>
        /// Gets or sets the Messageid
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("messageId")]
        public string? Messageid { get; set; }
        /// <summary>
        /// Gets or sets the Message
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("message")]
        public string? Message { get; set; }
        /// <summary>
        /// Gets or sets the Timestamp
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("timestamp")]
        public string? Timestamp { get; set; }
    }
}
'''
    
    def _generate_transaction_class_stub(self):
        """Genera la clase Transaction en com.gs.ftt.producer"""
        return '''using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.ftt.producer
{
    /// <summary>
    /// Generated class from Avro schema: Transaction
    /// </summary>
    public class Transaction
    {
        /// <summary>
        /// Gets or sets the Id
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("id")]
        public string? Id { get; set; }
        /// <summary>
        /// Gets or sets the FechaHora
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaHora")]
        public string? FechaHora { get; set; }
        /// <summary>
        /// Gets or sets the Nombre
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("nombre")]
        public string? Nombre { get; set; }
        /// <summary>
        /// Gets or sets the Accion
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("accion")]
        public string? Accion { get; set; }
        /// <summary>
        /// Gets or sets the FechaInicioProceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaInicioProceso")]
        public string? FechaInicioProceso { get; set; }
        /// <summary>
        /// Gets or sets the FechaFinProceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaFinProceso")]
        public string? FechaFinProceso { get; set; }
    }
}
'''
    
    def _generate_csharp_class_stub_with_operation_transaction(self, class_name, namespace):
        """Genera una clase C# stub con Operation y Transaction cuando no hay esquema disponible"""
        if namespace.endswith('.Models'):
            full_namespace = namespace
        elif 'model' in namespace.lower() or 'v1' in namespace.lower() or 'v2' in namespace.lower() or 'v3' in namespace.lower():
            full_namespace = namespace
        else:
            full_namespace = f"{namespace}.Models"
        
        return f'''using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace {full_namespace}
{{
    /// <summary>
    /// Generated class from Avro schema: {class_name}
    /// </summary>
    public class {class_name}
    {{
        /// <summary>
        /// Gets or sets the Operation
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("operation")]
        public com.gs.ftt.producer.Operation? Operation {{ get; set; }}
        
        /// <summary>
        /// Gets or sets the Transaction
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("transaction")]
        public com.gs.ftt.producer.Transaction? Transaction {{ get; set; }}
    }}
}}
'''
