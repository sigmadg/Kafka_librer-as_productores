import sys
import os
import subprocess
import shutil
import json
from library_config_vault import Application
from ..util import get_package, kebab_to_cammel, cammel_to_kebab, replace_path_sep, expand_path, get_jdk_environment
from .base_adapter_command import BaseAdapter
from .constants import (AUTOCONFIG_IMPORTS, POM_FILE, TP_LLAVES, JAVA_CODE_PATH, AVRO_COMMON_PACKAGE,
                       DEFAULT_LIBRARY_VERSION)
import subprocess
from ..registry import download_schemas, write_schema, config_app
from ..readme import add_readme_bean, add_readme

from ..utils import ProjectGenerator, TemplateLoader
from ..utils.project_generator_contants import SOURCE_CODE_PATH, CONFIG_PACKAGE, JAVA_RESOURCES, FACTORIES_PATH, \
    DOTNET_SOURCE_CODE_PATH, DOTNET_RESOURCES, DOTNET_CONFIG_PACKAGE, DOTNET_LISTENERS_PACKAGE
from ..utils.templates_constants import TEMPLATE_CONSUMER_CONFIG_CLASS_PATH, TEMPLATE_CONSUMER_POM, TEMPLATE_AUTO_CONFIG, \
    TEMPLATE_CONSUMER_PROPERTIES_PATH, TEMPLATE_CONSUMER_BEAN_PROPERTIES_PATH, TEMPLATE_CONSUMER_LISTENER_PATH, \
    TEMPLATE_CONSUMER_CONFIG_YML_PATH, TEMPLATE_CONSUMER_CSPROJ_PATH, TEMPLATE_CONSUMER_AUTOCONFIG_CS_PATH, \
    TEMPLATE_CONSUMER_LISTENER_CS_PATH, TEMPLATE_CONSUMER_APPSETTINGS_PATH, TEMPLATE_CONSUMER_APPSETTINGS_BEAN_PATH


class ConsumerAdapterCommand(BaseAdapter):
    def __init__(self, app: Application):
        self.app = app
        self.project_generator = ProjectGenerator(app)
        self.renderer = TemplateLoader(app)
        super().__init__(self.renderer)
        self.comand_exe = app.env.get_property('comandExe')
        self.consumer_parameters = app.env.get_property('parameters.consumer')
        self.schemas_path = app.env.get_property('folders.schemas')
        self.avro_tools_path = app.env.get_property('files.avroTools')
        self.avro_scheme_path = {
            "en": app.env.get_property('files.schemaTransactionAvro'),
            "es": app.env.get_property('files.schemaTransaccionAvro')
        }
        self.avro_templates_path = {
            "es": app.env.get_property('folders.avroTemplatesEsPath'),
            "en": app.env.get_property('folders.avroTemplatesEnPath')
        }

    def build_consumer_adapter(self, unidad_negocio, dominio, topics: list, **kwargs):
        use_dotnet = kwargs.get("use_dotnet", True)  # Por defecto usar .NET
        
        if use_dotnet:
            return self._build_consumer_adapter_dotnet(unidad_negocio, dominio, topics, **kwargs)
        else:
            return self._build_consumer_adapter_java(unidad_negocio, dominio, topics, **kwargs)
    
    def _build_consumer_adapter_java(self, unidad_negocio, dominio, topics: list, **kwargs):
        lang = kwargs.get("lang", "es")
        jdk_version = kwargs.get("jdk", "21")

        library_path = self._generate_consumer_template(unidad_negocio, dominio, **kwargs)

        avro_output_path = replace_path_sep(f'{library_path}/{JAVA_CODE_PATH}')

        avro_schemas_download_path = replace_path_sep(self.schemas_path)

        writer = config_app(self.app)(write_schema)

        topics = download_schemas(self.app.container.base_client(), topics=topics, handler=writer, output_directory=avro_schemas_download_path, **kwargs)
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

        # Función auxiliar para construir el comando de avro-tools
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
                            result = subprocess.run(
                                cmd_single,
                                capture_output=True, text=True, check=False, env=get_jdk_environment(jdk_version))
                            if result.returncode == 0:
                                print(f"   ✅ Compilación exitosa con solo el event_path")
                            else:
                                print(f"   ⚠️  Error persistente, pero continuando...")
                        else:
                            print(f"   ⚠️  Error persistente, pero continuando...")
                elif "Can't redefine" in error_output or "SchemaParseException" in error_output:
                    print(f"⚠️  Advertencia: Los esquemas {operation_avro_path} y {avro_event_path} definen la misma clase.")
                    print(f"   Esto es esperado cuando ambos esquemas tienen el mismo contenido.")
                    print(f"   Continuando con el proceso...")
                else:
                    print(f"⚠️  Error en compilación de avro-tools: {error_output}")
                    print(f"   Continuando con el proceso...")
            else:
                print(result.stdout)
                if result.stderr:
                    print(result.stderr)
            
            self._add_consumer_bean(unidad_negocio, dominio, library_path, topic["topic"], topic["event_class_canonical"])

            add_readme_bean(library_path, topic["topic"], topic["event_class_canonical"])

        avro_transaction_class_path = f'{library_path}/{AVRO_COMMON_PACKAGE}'

        if sys.platform == 'linux':
            subprocess.call(f"rm -fr {avro_transaction_class_path}", shell=True)
            # Intentar compilación Maven con manejo de errores mejorado
            result = subprocess.run(['bash', '-c', "mvn clean compile install"],
                           env=get_jdk_environment(jdk_version),
                           capture_output=True, text=True, check=False, cwd=library_path)
            
            if result.returncode != 0:
                error_output = (result.stderr or "") + (result.stdout or "")
                print(f"⚠️  Advertencia: Error al ejecutar Maven:")
                print(f"   Código de salida: {result.returncode}")
                print(f"   Últimas líneas del error:")
                # Mostrar solo las últimas líneas relevantes del error
                error_lines = error_output.split('\n')
                relevant_lines = [line for line in error_lines if any(keyword in line.upper() for keyword in ['ERROR', 'FAILURE', 'BUILD'])]
                if relevant_lines:
                    print('\n'.join(relevant_lines[-10:]))
                else:
                    print(error_output[-500:])  # Últimos 500 caracteres si no hay líneas con ERROR
                print(f"   Continuando con la generación del adaptador...")
            else:
                print("✅ Compilación Maven exitosa")

        else:

            result = subprocess.run([self.comand_exe, "-Command",
                                     f"Remove-Item -Recurse -Force -Confirm:$false '{avro_transaction_class_path}'"],
                                    capture_output=True, text=True, check=True)
            subprocess.run(
                [self.comand_exe, "-Command", "mvn clean compile install"],
                env=get_jdk_environment(jdk_version),
                capture_output=True, text=True, check=True, cwd=library_path, shell=True
            )

    def _generate_consumer_template(self, unidad_negocio, dominio, **kwargs):
        jdk_version = kwargs.get("jdk", "21")
        spring_version_raw = kwargs.get("spring", 3)
        # Extraer solo el número mayor de la versión de Spring Boot (ej: "3.0.0" -> 3, 3 -> 3)
        if isinstance(spring_version_raw, str):
            spring_version = int(spring_version_raw.split('.')[0])
        else:
            spring_version = int(spring_version_raw)
        version_key = f"{jdk_version}-{spring_version}"

        adapter_version = kwargs.get("adapter_version", "0.0.1")
        library_version = kwargs.get("library_version", DEFAULT_LIBRARY_VERSION)

        suffix = kwargs.get("suffix", None)
        if suffix is not None:
            suffix = f"-{suffix}"

        properties_file_name = f'{unidad_negocio}-{dominio}-consumer-config.properties'
        yml_file_name = f'{unidad_negocio}-{dominio}-consumer-custom-config.yml'

        unidad_negocio_cammel = kebab_to_cammel(unidad_negocio)
        dominio_cammel = kebab_to_cammel(dominio)
        autoconfig_class_name = unidad_negocio_cammel + dominio_cammel + "SecureConsumerAutoconfigure"


        library_tmp_path = self.project_generator.generate_library_structure(unidad_negocio, dominio, template='consumer', version_key=version_key,
                                                      suffix=suffix)

        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='consumer')

        package = get_package(unidad_negocio, dominio, template='consumer')

        self.renderer.render_and_write(TEMPLATE_CONSUMER_CONFIG_CLASS_PATH, {
            'unidad_negocio': unidad_negocio,
            'dominio': dominio,
            'properties_file_name': properties_file_name,
            'yml_file_name': yml_file_name,
            'autoconfig_class_name': autoconfig_class_name,
            'package': package
        }, f"{library_tmp_path}/{SOURCE_CODE_PATH}/{package_folder}/{CONFIG_PACKAGE}/{autoconfig_class_name}.java")

        self.renderer.render_and_write(TEMPLATE_CONSUMER_POM[version_key],{
            'unidad_negocio': unidad_negocio,
            'dominio': dominio,
            'suffix': suffix,
            'adapter_version': adapter_version,
            'library_version': library_version
        }, f"{library_tmp_path}/{POM_FILE}")

        self.renderer.render_and_write(TEMPLATE_AUTO_CONFIG[version_key],{
            'autoconfig_class_name': autoconfig_class_name,
            'package': package
        }, f"{library_tmp_path}/{JAVA_RESOURCES}/{FACTORIES_PATH[version_key]}/{AUTOCONFIG_IMPORTS[version_key]}")

        self.renderer.render_and_write(TEMPLATE_CONSUMER_PROPERTIES_PATH,{
            'consumer_keys_table_group': f'st-{unidad_negocio}-{dominio}-key-table',
            'keys_topic': TP_LLAVES,
            'global-parameters': self.consumer_parameters.get("globals", {})
        }, f"{library_tmp_path}/{JAVA_RESOURCES}/{properties_file_name}")

        yml_output = f"{library_tmp_path}/{JAVA_RESOURCES}/{yml_file_name}"

        self.renderer.copy_template(TEMPLATE_CONSUMER_CONFIG_YML_PATH, yml_output)

        return library_tmp_path


    def _add_consumer_bean(self, unidad_negocio, dominio, library_tmp_path, topic, schema, **kargs):

        schema_class = schema.split('.')[-1]

        properties_file_name = f'{unidad_negocio}-{dominio}-consumer-config.properties'

        self.renderer.render_and_write(TEMPLATE_CONSUMER_BEAN_PROPERTIES_PATH, {
            'beans': [
                {
                    "consumer_group_id": f"gr-{unidad_negocio}-{dominio}",
                    "topic": topic,
                    "value_class": schema,
                    "algorithm": kargs.get('algorithm', 'RSA'),
                    "bean_name": cammel_to_kebab(schema_class),
                    'bean-parameters': self.consumer_parameters.get("beans", {})
                }
            ]
        }, f'{library_tmp_path}/{JAVA_RESOURCES}/{properties_file_name}', write_mode='a')


        package = f"{get_package(unidad_negocio, dominio, template='consumer')}"
        package_path = get_package(unidad_negocio, dominio, is_folder=True, template='consumer')

        self.renderer.render_and_write(TEMPLATE_CONSUMER_LISTENER_PATH, {
            "package": package,
            "bean_name": cammel_to_kebab(schema_class),
            "bean_listener": schema_class
        }, f'{library_tmp_path}/{SOURCE_CODE_PATH}/{package_path}/listeners/{schema_class}Listener.java')

    def _build_consumer_adapter_dotnet(self, unidad_negocio, dominio, topics: list, **kwargs):
        """Genera un adaptador Consumer para .NET"""
        lang = kwargs.get("lang", "es")
        adapter_version = kwargs.get("adapter_version", "0.0.1")
        
        library_path = self._generate_consumer_template_dotnet(unidad_negocio, dominio, **kwargs)
        
        # Descargar esquemas Avro
        avro_schemas_download_path = replace_path_sep(self.schemas_path)
        writer = config_app(self.app)(write_schema)
        
        topics = download_schemas(self.app.container.base_client(), topics=topics, handler=writer,
                                   output_directory=avro_schemas_download_path, **kwargs)
        
        # Generar clases C# desde esquemas Avro
        self._generate_avro_classes_dotnet(library_path, avro_schemas_download_path, topics, lang, unidad_negocio, dominio)
        
        # Agregar listeners y beans de configuración para cada tópico
        for topic in topics:
            # Usar event_class_canonical para obtener el nombre correcto de la clase
            # Esto asegura que coincida con el nombre de la clase generada en Models
            schema_class = topic["event_class_canonical"].split('.')[-1] if "event_class_canonical" in topic else topic["event_class"].split('.')[-1]
            self._add_consumer_bean_dotnet(unidad_negocio, dominio, library_path, topic["topic"], 
                                          topic["event_class_canonical"], schema_class)
            self._add_consumer_listener_dotnet(unidad_negocio, dominio, library_path, schema_class, 
                                               topic["event_class_canonical"])
        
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

    def _generate_consumer_template_dotnet(self, unidad_negocio, dominio, **kwargs):
        """Genera la estructura y templates para un proyecto .NET Consumer"""
        suffix = kwargs.get("suffix", None)
        if suffix is not None:
            suffix = f"-{suffix}"
        
        adapter_version = kwargs.get("adapter_version", "0.0.1")
        
        properties_file_name = f'appsettings.json'
        
        unidad_negocio_cammel = kebab_to_cammel(unidad_negocio)
        dominio_cammel = kebab_to_cammel(dominio)
        autoconfig_class_name = unidad_negocio_cammel + dominio_cammel + "ConsumerAutoconfig"
        
        library_tmp_path = self.project_generator.generate_library_structure(
            unidad_negocio, dominio, template='consumer', suffix=suffix, use_dotnet=True
        )
        
        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='consumer')
        package = get_package(unidad_negocio, dominio, template='consumer')
        
        # Calcular rutas relativas a las librerías .NET
        library_refs = self._calculate_dotnet_library_paths(library_tmp_path)
        
        # Preparar contexto para el template
        # Nota: LibraryCipher no se referencia directamente porque CoreSecureConsumer ya la incluye
        template_context = {
            'unidad_negocio': unidad_negocio,
            'dominio': dominio,
            'suffix': suffix or '',
            'adapter_version': adapter_version,
            'coresecureconsumer_path': library_refs['coresecureconsumer'],
            'librarylogcommons_path': library_refs['librarylogcommons']
        }
        
        # Generar archivo .csproj
        self.renderer.render_and_write(TEMPLATE_CONSUMER_CSPROJ_PATH, template_context,
            f'{library_tmp_path}/LibraryConsumer{unidad_negocio}{dominio}{suffix or ""}.csproj')
        
        # Generar clase de autoconfiguración
        self.renderer.render_and_write(TEMPLATE_CONSUMER_AUTOCONFIG_CS_PATH, {
            'unidad_negocio': unidad_negocio,
            'dominio': dominio,
            'autoconfig_class_name': autoconfig_class_name,
            'package': package
        }, f'{library_tmp_path}/{DOTNET_SOURCE_CODE_PATH}/{package_folder}/{DOTNET_CONFIG_PACKAGE}/{autoconfig_class_name}.cs')
        
        # Generar appsettings.json
        consumer_keys_table_group = f'{unidad_negocio}-{dominio}'
        self.renderer.render_and_write(TEMPLATE_CONSUMER_APPSETTINGS_PATH, {
            'keys_topic': TP_LLAVES,
            'consumer_keys_table_group': consumer_keys_table_group,
            'global-parameters': self.consumer_parameters.get("globals", [])
        }, f'{library_tmp_path}/{properties_file_name}')
        
        return library_tmp_path

    def _add_consumer_bean_dotnet(self, unidad_negocio, dominio, library_tmp_path, topic, schema, schema_class, **kargs):
        """Agrega configuración de bean para un tópico en formato .NET (appsettings.json)"""
        properties_file_name = f'appsettings.json'
        bean_name = cammel_to_kebab(schema_class)
        
        # Leer appsettings.json existente y agregar el bean
        import json
        appsettings_path = f'{library_tmp_path}/{properties_file_name}'
        
        try:
            with open(appsettings_path, 'r') as f:
                config = json.load(f)
        except:
            config = {"GlobalConsumer": {"Beans": {}}}
        
        if "Beans" not in config.get("GlobalConsumer", {}):
            config.setdefault("GlobalConsumer", {})["Beans"] = {}
        
        config["GlobalConsumer"]["Beans"][bean_name] = {
            "Topic": topic,
            "ValueClass": schema,
            "GroupId": f"{unidad_negocio}-{dominio}-{bean_name}",
            "BootstrapServers": ["localhost:9092"]
        }
        
        # Agregar parámetros adicionales del bean si existen
        bean_params = self.consumer_parameters.get("beans", {})
        if bean_params:
            for param_name, param_value in bean_params.items():
                config["GlobalConsumer"]["Beans"][bean_name][param_name] = param_value
        
        with open(appsettings_path, 'w') as f:
            json.dump(config, f, indent=2)

    def _add_consumer_listener_dotnet(self, unidad_negocio, dominio, library_tmp_path, schema_class, value_class):
        """Agrega un listener C# para un tópico"""
        package = get_package(unidad_negocio, dominio, template='consumer')
        package_path = get_package(unidad_negocio, dominio, is_folder=True, template='consumer')
        bean_name = cammel_to_kebab(schema_class)
        
        # Convertir el namespace de Java a C# para value_class
        # Si value_class tiene formato Java (com.gs.demo.test.v1.model.demo.read.DemoRead),
        # extraer solo el nombre de la clase ya que tenemos el using statement
        if '.' in value_class:
            # Extraer solo el nombre de la clase (última parte después del punto)
            value_class_csharp = value_class.split('.')[-1]
        else:
            # Si ya es solo el nombre de la clase, usarlo directamente
            value_class_csharp = value_class
        
        self.renderer.render_and_write(TEMPLATE_CONSUMER_LISTENER_CS_PATH, {
            "package": package,
            "bean_name": bean_name,
            "bean_listener": schema_class,
            "value_class": value_class_csharp
        }, f'{library_tmp_path}/{DOTNET_SOURCE_CODE_PATH}/{package_path}/{DOTNET_LISTENERS_PACKAGE}/{schema_class}Listener.cs')

    def _generate_avro_classes_dotnet(self, library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio):
        """Genera clases C# desde esquemas Avro usando Apache.Avro codegen"""
        print(f"📦 Generando clases Avro para {len(topics)} tópico(s)...")
        print(f"   Ruta de esquemas: {avro_schemas_path}")
        try:
            # Intentar usar avrogen si está disponible
            avrogen_path = shutil.which("avrogen")
            if avrogen_path:
                try:
                    result = self._generate_avro_with_avrogen(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)
                    if result is not None:
                        return result
                except Exception as e:
                    print(f"⚠️  Error con avrogen: {e}")
                    print(f"   Generando clases básicas manualmente...")
            
            # Si no está disponible o falló, generar clases básicas manualmente
            print("⚠️  avrogen no está disponible o falló. Generando clases básicas desde esquemas...")
            return self._generate_avro_classes_manual(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)
        except Exception as e:
            print(f"⚠️  Error al generar clases Avro: {e}")
            print(f"   Generando clases básicas manualmente...")
            import traceback
            traceback.print_exc()
            return self._generate_avro_classes_manual(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)

    def _generate_avro_with_avrogen(self, library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio):
        """Genera clases C# usando avrogen tool"""
        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='consumer')
        models_path = f'{library_path}/{DOTNET_SOURCE_CODE_PATH}/{package_folder}/Models'
        os.makedirs(models_path, exist_ok=True)
        
        classes_generated = []
        for topic in topics:
            operation_avro_path = expand_path(f'{avro_schemas_path}/{topic["operation"]}.avsc')
            avro_event_path = expand_path(f'{avro_schemas_path}/{topic["subject"]}.avsc')
            
            # Usar event_class_canonical para obtener el nombre correcto de la clase
            expected_schema_name = topic["event_class_canonical"].split('.')[-1] if "event_class_canonical" in topic else topic["event_class"].split('.')[-1]
            
            # Generar clase para el evento
            if os.path.exists(avro_event_path):
                result = subprocess.run(
                    ['avrogen', '-s', avro_event_path, models_path],
                    capture_output=True,
                    text=True,
                    check=False
                )
                if result.returncode == 0:
                    # Verificar si el nombre generado coincide, si no, renombrar
                    generated_file = f'{models_path}/{expected_schema_name}.cs'
                    if not os.path.exists(generated_file):
                        # Buscar el archivo generado (puede tener otro nombre)
                        import glob
                        generated_files = glob.glob(f'{models_path}/*.cs')
                        if generated_files:
                            # Renombrar el archivo generado al nombre esperado
                            old_file = generated_files[0]
                            if old_file != generated_file:
                                os.rename(old_file, generated_file)
                                print(f"   Renombrado {old_file} a {expected_schema_name}.cs")
                    print(f"✅ Clase generada desde {avro_event_path}")
                    classes_generated.append(expected_schema_name)
                else:
                    print(f"⚠️  Error al generar clase desde {avro_event_path}: {result.stderr}")
                    # Fallback a generación manual para este tópico
                    continue
            else:
                print(f"⚠️  Esquema no encontrado: {avro_event_path}")
                # Continuar para generar clase stub en _generate_avro_classes_manual
        
        # Si no se generaron todas las clases, usar generación manual como fallback
        if len(classes_generated) < len(topics):
            return self._generate_avro_classes_manual(library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio)
        
        return classes_generated

    def _generate_avro_classes_manual(self, library_path, avro_schemas_path, topics, lang, unidad_negocio, dominio):
        """Genera clases C# básicas manualmente desde esquemas Avro"""
        package_folder = get_package(unidad_negocio, dominio, is_folder=True, template='consumer')
        package = get_package(unidad_negocio, dominio, template='consumer')
        models_path = f'{library_path}/{DOTNET_SOURCE_CODE_PATH}/{package_folder}/Models'
        os.makedirs(models_path, exist_ok=True)
        
        classes_generated = []
        
        for topic in topics:
            avro_event_path = expand_path(f'{avro_schemas_path}/{topic["subject"]}.avsc')
            # Usar event_class_canonical para obtener el nombre correcto de la clase
            # Esto asegura que coincida con lo que se usa en el listener
            schema_name = topic["event_class_canonical"].split('.')[-1] if "event_class_canonical" in topic else topic["event_class"].split('.')[-1]
            
            if not os.path.exists(avro_event_path):
                print(f"⚠️  Esquema no encontrado: {avro_event_path}")
                print(f"   Generando clase stub para {schema_name}...")
                # Generar clase stub si no hay esquema
                class_content = self._generate_csharp_class_stub(schema_name, package)
                class_file = f'{models_path}/{schema_name}.cs'
                with open(class_file, 'w') as f:
                    f.write(class_content)
                print(f"✅ Clase stub C# generada: {class_file}")
                classes_generated.append(schema_name)
                continue
            
            try:
                with open(avro_event_path, 'r') as f:
                    schema = json.load(f)
                
                # Extraer información del esquema
                # Si el esquema tiene un nombre, usarlo; si no, usar el nombre de event_class_canonical
                schema_name_from_schema = schema.get('name')
                if schema_name_from_schema:
                    # Verificar si el nombre del esquema coincide con el esperado
                    # Si no, usar el nombre de event_class_canonical para mantener consistencia
                    expected_name = topic["event_class_canonical"].split('.')[-1] if "event_class_canonical" in topic else topic["event_class"].split('.')[-1]
                    if schema_name_from_schema.lower() != expected_name.lower():
                        print(f"⚠️  Nombre del esquema ({schema_name_from_schema}) no coincide con el esperado ({expected_name})")
                        print(f"   Usando nombre esperado: {expected_name}")
                        schema_name = expected_name
                    else:
                        schema_name = schema_name_from_schema
                else:
                    schema_name = topic["event_class_canonical"].split('.')[-1] if "event_class_canonical" in topic else topic["event_class"].split('.')[-1]
                
                schema_namespace = schema.get('namespace', package)
                fields = schema.get('fields', [])
                
                # Generar clase C# básica
                class_content = self._generate_csharp_class_from_avro(schema_name, schema_namespace, fields, package)
                
                class_file = f'{models_path}/{schema_name}.cs'
                with open(class_file, 'w') as f:
                    f.write(class_content)
                
                print(f"✅ Clase C# generada: {class_file}")
                classes_generated.append(schema_name)
            except Exception as e:
                print(f"⚠️  Error al generar clase desde {avro_event_path}: {e}")
                # Generar clase stub como fallback
                print(f"   Generando clase stub para {schema_name}...")
                class_content = self._generate_csharp_class_stub(schema_name, package)
                class_file = f'{models_path}/{schema_name}.cs'
                with open(class_file, 'w') as f:
                    f.write(class_content)
                print(f"✅ Clase stub C# generada: {class_file}")
                classes_generated.append(schema_name)
        
        return classes_generated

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
                    csharp_type = field_type.get('name', 'object')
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
            
            properties.append(f'        [System.Text.Json.Serialization.JsonPropertyName("{json_property_name}")]')
            properties.append(f'        public {csharp_type}? {property_name} {{ get; set; }}')
        
        properties_str = '\n'.join(properties) if properties else '        // No fields defined'
        
        return f'''using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace {namespace}.Models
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
        return f'''using System;

namespace {namespace}.Models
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

    def _calculate_dotnet_library_paths(self, library_path):
        """Calcula las rutas relativas desde el proyecto generado hasta las librerías .NET"""
        import os.path
        
        # Obtener ruta absoluta del proyecto generado
        project_abs_path = os.path.abspath(library_path)
        
        # El proyecto está en: async-api-clone/output/library-consumer-xxx/
        # Las librerías están en: Librerias-Net/coresecureconsumer/, etc.
        # Necesitamos subir desde output/ hasta Librerias-Net/
        
        # Desde output/library-consumer-xxx/ subimos 3 niveles para llegar a Librerias-Net/
        # 1 nivel: output/
        # 2 niveles: async-api-clone/
        # 3 niveles: Librerias-Net/
        base_dir = os.path.dirname(os.path.dirname(os.path.dirname(project_abs_path)))
        
        # Verificar que realmente llegamos a Librerias-Net buscando las librerías
        # Si no las encontramos, intentar desde el directorio padre
        if not os.path.exists(os.path.join(base_dir, 'coresecureconsumer')):
            # Intentar desde el directorio padre (por si output está en otro lugar)
            alt_base = os.path.dirname(base_dir)
            if os.path.exists(os.path.join(alt_base, 'coresecureconsumer')):
                base_dir = alt_base
        
        # Buscar las librerías
        coresecureconsumer_path = None
        librarycipher_path = None
        librarylogcommons_path = None
        
        # CoreSecureConsumer: Librerias-Net/coresecureconsumer/CoreSecureConsumer/CoreSecureConsumer.csproj
        consumer_path = os.path.join(base_dir, 'coresecureconsumer', 'CoreSecureConsumer', 'CoreSecureConsumer.csproj')
        if os.path.exists(consumer_path):
            coresecureconsumer_path = os.path.relpath(consumer_path, project_abs_path)
        else:
            # Fallback: intentar desde el directorio padre
            alt_base = os.path.dirname(base_dir)
            alt_path = os.path.join(alt_base, 'coresecureconsumer', 'CoreSecureConsumer', 'CoreSecureConsumer.csproj')
            if os.path.exists(alt_path):
                coresecureconsumer_path = os.path.relpath(alt_path, project_abs_path)
            else:
                coresecureconsumer_path = '../../coresecureconsumer/CoreSecureConsumer/CoreSecureConsumer.csproj'
        
        # LibraryDataStreamingCommons: Librerias-Net/librarylogcommons/LibraryDataStreamingCommons/LibraryDataStreamingCommons.csproj
        commons_path = os.path.join(base_dir, 'librarylogcommons', 'LibraryDataStreamingCommons', 'LibraryDataStreamingCommons.csproj')
        if os.path.exists(commons_path):
            librarylogcommons_path = os.path.relpath(commons_path, project_abs_path)
        else:
            alt_base = os.path.dirname(base_dir)
            alt_path = os.path.join(alt_base, 'librarylogcommons', 'LibraryDataStreamingCommons', 'LibraryDataStreamingCommons.csproj')
            if os.path.exists(alt_path):
                librarylogcommons_path = os.path.relpath(alt_path, project_abs_path)
            else:
                librarylogcommons_path = '../../librarylogcommons/LibraryDataStreamingCommons/LibraryDataStreamingCommons.csproj'
        
        # LibraryCipher - puede no existir como proyecto separado
        # CoreSecureConsumer ya incluye la referencia a LibraryCipher internamente
        librarycipher_path = None
        cipher_path = os.path.join(base_dir, 'librarycipher', 'LibraryCipher', 'LibraryCipher', 'LibraryCipher.csproj')
        if os.path.exists(cipher_path):
            librarycipher_path = os.path.relpath(cipher_path, project_abs_path).replace('\\', '/')
        else:
            # Intentar otras ubicaciones posibles
            alt_base = os.path.dirname(base_dir)
            alt_path = os.path.join(alt_base, 'librarycipher', 'LibraryCipher', 'LibraryCipher', 'LibraryCipher.csproj')
            if os.path.exists(alt_path):
                librarycipher_path = os.path.relpath(alt_path, project_abs_path).replace('\\', '/')
            # También intentar con guión
            alt_path2 = os.path.join(base_dir, 'library-cipher', 'LibraryCipher', 'LibraryCipher', 'LibraryCipher.csproj')
            if os.path.exists(alt_path2):
                librarycipher_path = os.path.relpath(alt_path2, project_abs_path).replace('\\', '/')
        
        return {
            'coresecureconsumer': coresecureconsumer_path.replace('\\', '/'),
            'librarycipher': librarycipher_path,  # Puede ser None
            'librarylogcommons': librarylogcommons_path.replace('\\', '/')
        }
