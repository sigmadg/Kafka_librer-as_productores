import os
from infrastructure.util import get_package, replace_path_sep
from infrastructure.constants import (
    PATH_SEP, SOURCE_CODE_PATH, JAVA_RESOURCES, FACTORIES_PATH
)
from typing import TypedDict, Literal
from startup import app


STRING_PROJECT_NAME = {
    'producer': lambda unidad_negocio, dominio: f"simple-producer-{unidad_negocio}-{dominio}",
    'consumer': lambda unidad_negocio, dominio: f"simple-consumer-{unidad_negocio}-{dominio}"
}


class ProjectParamters(TypedDict):
    suffix: str
    version_key: str
    template: Literal['producer', 'consumer']


def generate_project_structure(unidad_negocio, dominio, **kwargs: ProjectParamters):
    '''

    :param unidad_negocio:
    :param dominio:
    :param kwargs:
    args:
        suffix: project suffix
        version_key: project version key jdk-spring-boot-version
        template: template to use
    :return:
    '''
    suffix = kwargs.get("suffix", None)
    version_key = kwargs.get("version_key", None)

    template = kwargs.get("template")

    library = STRING_PROJECT_NAME[template](unidad_negocio, dominio)

    if suffix is not None:
        library = library + suffix

    output_path = app.get_environment().get_property("folders.default_example_output")

    project_path = replace_path_sep(f"{output_path}/{library}")
    os.makedirs(project_path + SOURCE_CODE_PATH, exist_ok=True)
    os.makedirs(project_path + JAVA_RESOURCES, exist_ok=True)
    os.makedirs(project_path + JAVA_RESOURCES + FACTORIES_PATH[version_key], exist_ok=True)

    #copytree(TEMPLATE_PATH + PATH_SEP + library_template, project_path)

    get_package(unidad_negocio, dominio, is_folder=True, template='producer')

    package_folder = get_package(unidad_negocio, dominio, is_folder=True, template=template)

    base_package = os.path.abspath(project_path + SOURCE_CODE_PATH + PATH_SEP + package_folder)

    os.makedirs(base_package, exist_ok=True)

    return project_path

