import os
from .util import get_package
from .constants import (
    PATH_SEP
)
from config import (
    SOURCE_CODE_PATH,
    JAVA_RESOURCES,
    CONFIG_PACKAGE,
    FACTORIES_PATH,
    LISTENERS_PACKAGE,
    TMP_FOLDER
)


STRING_PROJECT_NAME = {
    'producer': lambda unidad_negocio, dominio: f"library-producer-{unidad_negocio}-{dominio}",
    'consumer': lambda unidad_negocio, dominio: f"library-consumer-{unidad_negocio}-{dominio}"
}


def generate_library_structure(unidad_negocio, dominio, **kwargs):
    suffix = kwargs.get("suffix", None)
    version_key = kwargs.get("version_key", None)

    template = kwargs.get("template")

    library = STRING_PROJECT_NAME[template](unidad_negocio, dominio)

    if suffix is not None:
        library = library + suffix



    library_tmp_path = TMP_FOLDER + PATH_SEP + library
    os.makedirs(f"{library_tmp_path}/{SOURCE_CODE_PATH}", exist_ok=True)
    os.makedirs(f"{library_tmp_path}/{JAVA_RESOURCES}", exist_ok=True)
    os.makedirs(library_tmp_path + JAVA_RESOURCES + FACTORIES_PATH[version_key], exist_ok=True)

    get_package(unidad_negocio, dominio, is_folder=True, template='producer')

    package_folder = get_package(unidad_negocio, dominio, is_folder=True, template=template)

    base_package = os.path.abspath(library_tmp_path + SOURCE_CODE_PATH + PATH_SEP + package_folder)

    os.makedirs(base_package, exist_ok=True)
    os.makedirs(base_package + PATH_SEP + CONFIG_PACKAGE, exist_ok=True)


    #os.makedirs(base_package + PATH_SEP + MODEL_PACKAGE, exist_ok=True)

    if template == 'consumer':
        os.makedirs(base_package + PATH_SEP + LISTENERS_PACKAGE, exist_ok=True)

    return library_tmp_path

