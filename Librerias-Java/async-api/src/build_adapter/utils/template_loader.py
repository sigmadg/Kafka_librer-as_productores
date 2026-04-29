import chevron
import os

from library_config_vault  import Application
from library_config_vault.util import replace_path_sep, expand_path
import shutil

from ..util import abs_path


class TemplateLoader:
    def __init__(self, app: Application):
        self._cache = {}
        self.app = app
        templates_path_config = self.app.env.resolve_value("${folders.templates}")
        # Si la ruta es relativa, convertirla a absoluta basada en el directorio del proyecto
        if templates_path_config.startswith('./') or templates_path_config.startswith('.\\'):
            # Obtener el directorio raíz del proyecto (donde está src/)
            current_file_dir = os.path.dirname(os.path.abspath(__file__))
            project_root = os.path.dirname(os.path.dirname(os.path.dirname(current_file_dir)))
            self.templates_path = os.path.join(project_root, templates_path_config.lstrip('./\\'))
        else:
            self.templates_path = templates_path_config

    def copy_template(self, template, path):
        try:
            shutil.copyfile(expand_path(replace_path_sep(f"{self.templates_path}/{template}")), abs_path(path))
            print(f"Template copied successfully from {template} to {template}")
        except shutil.SameFileError:
            print("Source and destination files are the same.")
        except FileNotFoundError:
            print(f"Template {template} not found.")
        except Exception as e:
            print(f"An error occurred: {e}")

    def _load_template(self, path):
        try:
            with open(path, 'r') as file_tpl:
                return file_tpl.read()
        except FileNotFoundError:
            # Intentar con ruta relativa desde el directorio del proyecto
            current_file_dir = os.path.dirname(os.path.abspath(__file__))
            project_root = os.path.dirname(os.path.dirname(os.path.dirname(current_file_dir)))
            # Extraer la parte relativa del template (ej: consumer-templates/ConsumerConfig.java.mustache)
            template_rel = path.replace(self.templates_path, "").lstrip("/\\")
            alt_path = os.path.join(project_root, "src", "templates", template_rel)
            if os.path.exists(alt_path):
                with open(alt_path, 'r') as file_tpl:
                    return file_tpl.read()
            # Si aún no existe, intentar construir la ruta desde el nombre del template
            raise FileNotFoundError(f"Template no encontrado: {path} (también intenté: {alt_path})")


    def render(self, template: str, parameters: dict):
        template_str = self._cache.get(template, None)

        if template_str is None:
            # Construir la ruta del template
            template_rel_path = replace_path_sep(f"{self.templates_path}/{template}")
            template_path = os.path.abspath(template_rel_path)
            
            # Si no existe, intentar con ruta relativa desde el proyecto
            if not os.path.exists(template_path):
                current_file_dir = os.path.dirname(os.path.abspath(__file__))
                project_root = os.path.dirname(os.path.dirname(os.path.dirname(current_file_dir)))
                alt_path = os.path.join(project_root, "src", "templates", template.replace("\\", "/"))
                if os.path.exists(alt_path):
                    template_path = alt_path
            
            template_str = self._load_template(template_path)
            self._cache[template] = template_str

        return chevron.render(template_str, parameters)

    def render_and_write(self, template: str, parameters: dict, path, write_mode='w'):
        result = self.render(template, parameters)
        formated_path = replace_path_sep(path)
        with open(formated_path, write_mode) as file:
            file.write(result)

