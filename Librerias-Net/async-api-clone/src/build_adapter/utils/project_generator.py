import os

from library_config_vault import Application
from ..util import replace_path_sep, BASE_PACKAGE_SELECTOR
from ..utils.project_generator_contants import SOURCE_CODE_PATH, JAVA_RESOURCES, FACTORIES_PATH, CONFIG_PACKAGE, \
    LISTENERS_PACKAGE, DOTNET_SOURCE_CODE_PATH, DOTNET_RESOURCES, DOTNET_CONFIG_PACKAGE, DOTNET_LISTENERS_PACKAGE

STRING_PROJECT_NAME = {
    'producer': lambda unidad_negocio, dominio: f"library-producer-{unidad_negocio}-{dominio}",
    'consumer': lambda unidad_negocio, dominio: f"library-consumer-{unidad_negocio}-{dominio}"
}

class ProjectGenerator:
    def __init__(self, app: Application):
        self.app = app
        self.output_path = app.env.get_property("folders.output")

    def generate_library_structure(self, unidad_negocio, dominio, **kwargs):
        suffix = kwargs.get("suffix", None)
        version_key = kwargs.get("version_key", None)
        use_dotnet = kwargs.get("use_dotnet", False)

        template = kwargs.get("template")

        library = STRING_PROJECT_NAME[template](unidad_negocio, dominio)

        if suffix is not None:
            library = library + suffix

        library_tmp_path = f"{self.output_path}/{library}"
        
        if use_dotnet:
            # .NET structure
            self._make_folders(f"{library_tmp_path}/{DOTNET_SOURCE_CODE_PATH}")
            self._make_folders(f"{library_tmp_path}/{DOTNET_RESOURCES}")
            
            package_folder = self.get_package(unidad_negocio, dominio, is_folder=True, template=template)
            
            base_package = os.path.abspath(
                replace_path_sep(f"{library_tmp_path}/{DOTNET_SOURCE_CODE_PATH}/{package_folder}")
            )
            
            self._make_folders(base_package)
            self._make_folders(f"{base_package}/{DOTNET_CONFIG_PACKAGE}")
            self._make_folders(f"{base_package}/Models")
            
            if template == 'consumer':
                self._make_folders(f"{base_package}/{DOTNET_LISTENERS_PACKAGE}")
        else:
            # Java structure (legacy)
            self._make_folders(f"{library_tmp_path}/{SOURCE_CODE_PATH}")
            self._make_folders(f"{library_tmp_path}/{JAVA_RESOURCES}")
            if version_key:
                self._make_folders(f"{library_tmp_path}/{JAVA_RESOURCES}/{FACTORIES_PATH[version_key]}")

            self.get_package(unidad_negocio, dominio, is_folder=True, template='producer')

            package_folder = self.get_package(unidad_negocio, dominio, is_folder=True, template=template)

            base_package = os.path.abspath(
                replace_path_sep(f"{library_tmp_path}/{SOURCE_CODE_PATH}/{package_folder}")
            )

            self._make_folders(base_package)
            self._make_folders(f"{base_package}/{CONFIG_PACKAGE}")

            if template == 'consumer':
                self._make_folders(f"{base_package}/{LISTENERS_PACKAGE}")

        return library_tmp_path

    def _make_folders(self, path):
        os.makedirs(replace_path_sep(path), exist_ok=True)

    def get_package(self, unidad_negocio, dominio, is_folder=False, **kwargs):
        package_list = BASE_PACKAGE_SELECTOR[kwargs.get("template")].split(".")
        package_list.extend(unidad_negocio.split("-"))
        package_list.extend(dominio.split("-"))

        join_char = "."
        if is_folder:
            join_char = os.path.sep

        return join_char.join(package_list)
