from util import TMPL_CONSUMER_CONTROLLER, TMPL_CONSUMER_LOCAL_PROPERTIES, TMPL_CONSUMER_PROPERTIES, \
    TMPL_CONSUMER_APPLICATION, get_jdk_environment
from .command_commons import render_and_write, REGEX_TOPICO
from infrastructure.constants import SOURCE_CODE_PATH, PATH_SEP, JAVA_RESOURCES
from infrastructure.util import get_package, kebab_to_cammel, kebab_dot_sep, replace_path_sep
from util.template_loader import TMPL_POM_XML
import subprocess

def create_simple_consumer_project(unidad_negocio, dominio, project_path, topics, adapter_version, version_key=None, suffix=None):
    package_folder = get_package(unidad_negocio, dominio, is_folder=True, template="consumer")
    package = get_package(unidad_negocio, dominio, is_folder=False, template="consumer")

    simple_consumer_app_class = f"{project_path}/{SOURCE_CODE_PATH}/{package_folder}/SimpleConsumer.java"

    render_and_write(TMPL_CONSUMER_APPLICATION, {
        'package': package
    }, simple_consumer_app_class)

    dot_unidad_negocio = kebab_dot_sep(unidad_negocio)
    dot_dominio = kebab_dot_sep(dominio)

    beans = []

    for topic in topics:
        match = REGEX_TOPICO.findall(topic)
        bean_name = f"{match[0][2]}-{match[0][3]}".lower()
        listener_package = f"com.gs.ftt.consumer.{dot_unidad_negocio}.{dot_dominio}.listeners".lower()
        bean_package = f"com.gs.{kebab_dot_sep(match[0][0])}.{kebab_dot_sep(match[0][1])}.model.{kebab_dot_sep(match[0][2])}.{kebab_dot_sep(match[0][3])}".lower()
        class_type = kebab_to_cammel(bean_name)
        beans.append({
            'listener-package': listener_package,
            'bean-package': bean_package,
            'bean-class-type': class_type,
            'bean-name': bean_name,
            'bean-name-lower-cammel-case': class_type[0].lower() + class_type[1:]
        })

    consumer_main_class = f"{project_path}/{SOURCE_CODE_PATH}/{package_folder}/MainConsumer.java"

    render_and_write(TMPL_CONSUMER_CONTROLLER, {
        'package': package,
        'beans': beans
    }, consumer_main_class)

    consumer_pom = f"{project_path}/pom.xml"
    library_name = f"library-consumer-{unidad_negocio}-{dominio}"
    if suffix is not None:
        library_name += f"-{suffix}"

    render_and_write(TMPL_POM_XML[version_key], {
        'project-name': f'simple-consumer-{unidad_negocio}-{dominio}',
        'library-name': library_name,
        'adapter-version': adapter_version
    }, consumer_pom)

    yaml_config = f"{project_path}/{JAVA_RESOURCES}/application.yml"

    render_and_write(TMPL_CONSUMER_PROPERTIES, {
        'application-id': f"simple-consumer-{unidad_negocio}-{dominio}",
        'beans': beans
    }, yaml_config)

    local_profile = f"{project_path}/{JAVA_RESOURCES}/application-local.yml"
    render_and_write(TMPL_CONSUMER_LOCAL_PROPERTIES, {
    }, local_profile)


    subprocess.call(f"mvn clean compile package", shell=True, env=get_jdk_environment(version_key), cwd=project_path)
