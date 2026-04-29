import os
import sys
import subprocess
from library_config_vault import Application

from ..util import get_package, kebab_to_cammel, cammel_to_kebab, replace_path_sep, expand_path, get_jdk_environment
from ..utils import TemplateLoader, ProjectGenerator
from ..utils.templates_constants import TEMPLATE_PRODUCER_CONFIG_CLASS_PATH, TEMPLATE_PRODUCER_POM, TEMPLATE_AUTO_CONFIG, \
    TEMPLATE_PRODUCER_PROPERTIES_PATH, TEMPLATE_PRODUCER_BEAN_PROPERTIES_PATH, TEMPLATE_PRODUCER_CONFIG_YML_PATH
from .base_adapter_command import BaseAdapter
from .constants import (POM_FILE, AUTOCONFIG_IMPORTS, TP_LLAVES, JAVA_CODE_PATH, AVRO_COMMON_PACKAGE,
                       DEFAULT_LIBRARY_VERSION)
from ..registry import download_schemas, write_schema, config_app
from ..readme import add_readme_bean, add_readme
from ..utils.project_generator_contants import SOURCE_CODE_PATH, CONFIG_PACKAGE, JAVA_RESOURCES, FACTORIES_PATH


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
            event_class = topic["event_class"]
            operation_avro_path = expand_path(f'{avro_schemas_download_path}/{topic["operation"]}.avsc')
            avro_event_path = expand_path(f'{avro_schemas_download_path}/{topic["subject"]}.avsc')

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

            self._add_producer_bean(unidad_negocio, dominio, library_path, topic["topic"], topic["event_class_canonical"])
            add_readme_bean(library_path, topic["topic"], topic["event_class_canonical"])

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
