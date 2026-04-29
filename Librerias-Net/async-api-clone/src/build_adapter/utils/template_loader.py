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
            # FIX-TEMPLATE: Leer en UTF-8 para evitar problemas de encoding
            with open(path, 'r', encoding='utf-8') as file_tpl:
                return file_tpl.read()
        except FileNotFoundError:
            # Intentar con ruta relativa desde el directorio del proyecto
            current_file_dir = os.path.dirname(os.path.abspath(__file__))
            project_root = os.path.dirname(os.path.dirname(os.path.dirname(current_file_dir)))
            # Extraer la parte relativa del template (ej: consumer-templates/ConsumerConfig.java.mustache)
            template_rel = path.replace(self.templates_path, "").lstrip("/\\")
            alt_path = os.path.join(project_root, "src", "templates", template_rel)
            if os.path.exists(alt_path):
                # FIX-TEMPLATE: Leer en UTF-8 para evitar problemas de encoding
                with open(alt_path, 'r', encoding='utf-8') as file_tpl:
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
        
        # FIX-TEMPLATE: Normalizar line endings a LF y remover caracteres de control inválidos
        # Normalizar line endings a LF (\n)
        result = result.replace('\r\n', '\n').replace('\r', '\n')
        
        # Remover caracteres de control inválidos (0x00-0x08, 0x0B, 0x0C, 0x0E-0x1F, 0x7F)
        # Mantener: \t (0x09), \n (0x0A)
        cleaned_result = ""
        for char in result:
            code = ord(char)
            # Permitir: tab (9), LF (10), y caracteres >= 32 excepto DEL (127)
            if code == 9 or code == 10 or (code >= 32 and code != 127):
                cleaned_result += char
            # Reemplazar otros caracteres de control con espacio
            elif code < 32:
                cleaned_result += " "
            # Reemplazar DEL (127) con espacio
            elif code == 127:
                cleaned_result += " "
        
        # FIX-TEMPLATE: Validar y corregir estructura XML para archivos .csproj
        if formated_path.endswith('.csproj'):
            import re
            # Remover líneas vacías excesivas y normalizar espacios
            lines = cleaned_result.split('\n')
            normalized_lines = []
            prev_empty = False
            for line in lines:
                stripped = line.rstrip()
                # Remover caracteres de control invisibles de cada línea
                clean_line = ''.join(char for char in stripped if ord(char) >= 32 or char in '\t\n')
                
                # Evitar múltiples líneas vacías consecutivas
                if not clean_line.strip():
                    if not prev_empty:
                        normalized_lines.append('')
                        prev_empty = True
                else:
                    normalized_lines.append(clean_line)
                    prev_empty = False
            
            cleaned_result = '\n'.join(normalized_lines)
            
            # Asegurar que termine con </Project>
            cleaned_result = cleaned_result.rstrip()
            if not cleaned_result.endswith('</Project>'):
                # Si hay un </Project> parcial o mal formado, reemplazarlo
                cleaned_result = re.sub(r'</Project>.*$', '</Project>', cleaned_result, flags=re.DOTALL)
                if not cleaned_result.endswith('</Project>'):
                    cleaned_result += '\n</Project>\n'
            
            # Asegurar que <PropertyGroup> esté cerrado antes de <ItemGroup>
            # Buscar <PropertyGroup> sin cierre antes del primer <ItemGroup>
            item_group_pos = cleaned_result.find('<ItemGroup>')
            if item_group_pos > 0:
                before_itemgroup = cleaned_result[:item_group_pos]
                # Contar <PropertyGroup> y </PropertyGroup> antes de <ItemGroup>
                open_props = before_itemgroup.count('<PropertyGroup>')
                close_props = before_itemgroup.count('</PropertyGroup>')
                if open_props > close_props:
                    # Hay PropertyGroup sin cerrar, insertar cierre justo antes del primer <ItemGroup>
                    insert_pos = item_group_pos
                    # Buscar el último <PropertyGroup> sin cerrar
                    last_prop_start = before_itemgroup.rfind('<PropertyGroup>')
                    if last_prop_start >= 0:
                        # Insertar </PropertyGroup> justo antes de <ItemGroup>
                        cleaned_result = (
                            cleaned_result[:insert_pos] +
                            '  </PropertyGroup>\n\n' +
                            cleaned_result[insert_pos:]
                        )
            
            # Validación final: asegurar que no haya caracteres de control (0x01, etc.)
            final_cleaned = ""
            for char in cleaned_result:
                code = ord(char)
                # Permitir: tab (9), LF (10), CR (13), y caracteres >= 32 excepto DEL (127)
                if code == 9 or code == 10 or code == 13 or (code >= 32 and code != 127):
                    final_cleaned += char
                # Reemplazar otros caracteres de control con espacio
                elif code < 32:
                    final_cleaned += " "
                # Reemplazar DEL (127) con espacio
                elif code == 127:
                    final_cleaned += " "
            
            cleaned_result = final_cleaned
        
        # Escribir en UTF-8 con LF explícito
        with open(formated_path, 'w', encoding='utf-8', newline='\n') as file:
            file.write(cleaned_result)

