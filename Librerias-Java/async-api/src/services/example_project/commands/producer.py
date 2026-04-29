from util import get_jdk_environment
from .command_commons import render_and_write, REGEX_TOPICO, copy_file
from infrastructure.constants import SOURCE_CODE_PATH, PATH_SEP, JAVA_RESOURCES
from infrastructure.util import get_package, kebab_to_cammel, kebab_dot_sep
from util.template_loader import TMPL_PRODUCER_APPLICATION, TMPL_PRODUCER_CONTROLLER, TMPL_POM_XML, \
    TMPL_PRODUCER_PROPERTIES, TMPL_PRODUCER_LOCAL_PROPERTIES
import os
import subprocess


def create_simple_producer_project(unidad_negocio, dominio, project_path, topics, adapter_version, version_key, suffix=None):
    package_folder = get_package(unidad_negocio, dominio, is_folder=True, template="producer")
    package = get_package(unidad_negocio, dominio, is_folder=False, template="producer", version_key=None)

    render_and_write(TMPL_PRODUCER_APPLICATION, {
        'package': package
    }, os.path.abspath(project_path + SOURCE_CODE_PATH + PATH_SEP + package_folder + PATH_SEP + "SimpleProducer.java"))

    dot_unidad_negocio = kebab_dot_sep(unidad_negocio)
    dot_dominio = kebab_dot_sep(dominio)

    beans = []

    for topic in topics:
        match = REGEX_TOPICO.findall(topic)
        bean_name = f"{match[0][2]}-{match[0][3]}".lower()
        bean_package = f"com.gs.{kebab_dot_sep(match[0][0])}.{kebab_dot_sep(match[0][1])}.model.{kebab_dot_sep(match[0][2])}.{kebab_dot_sep(match[0][3])}".lower()
        class_type = kebab_to_cammel(bean_name)
        beans.append({
            'bean-package': bean_package,
            'bean-class-type': class_type,
            'bean-name-lower-cammel-case': class_type[0].lower() + class_type[1:],
            'bean-name': bean_name,
            'last': False
        })

    beans[-1]['last']=True

    main_class = f"{project_path}/{SOURCE_CODE_PATH}/{package_folder}/MainController.java"
    render_and_write(TMPL_PRODUCER_CONTROLLER, {
        'package': package,
        'beans': beans
    }, main_class )

    pom_xml = f"{project_path}/pom.xml"

    library_name = f"library-producer-{unidad_negocio}-{dominio}"
    if suffix is not None:
        library_name += f"-{suffix}"

    render_and_write(TMPL_POM_XML[version_key], {
        'project-name': f'simple-producer-{unidad_negocio}-{dominio}',
        'library-name': library_name,
        'adapter-version': adapter_version
    }, pom_xml)

    configuration = f"{project_path}/{JAVA_RESOURCES}/application.yml"
    render_and_write(TMPL_PRODUCER_PROPERTIES, {
        'application-id': f"simple-producer-{unidad_negocio}-{dominio}",
        'beans': beans
    }, configuration)

    copy_file(TMPL_PRODUCER_LOCAL_PROPERTIES, f"{project_path}/{JAVA_RESOURCES}/application-local.yml")

    subprocess.call(f"mvn clean compile package", shell=True, env=get_jdk_environment(version_key), cwd=project_path)

