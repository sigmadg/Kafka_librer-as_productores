import chevron
import re
import shutil
import os
from infrastructure.util import replace_path_sep
from util.template_loader import load_template

REGEX_TOPICO = re.compile("^TP-([a-zA-Z\-]+)-(V\d)+-([a-zA-Z\-]+)-(ADD|UPDATE|READ|DELETE)$")

template_cache = {

}

def abs_path(path):
    return os.path.abspath(replace_path_sep(path))

def render_and_write(template: str, parameters: dict, path):
    template_str = template_cache.get(template, None)
    full_path = abs_path(path)
    if template_str is None:
        template_str = load_template(template)
        template_cache[template] = template_str
    result = chevron.render(template_str, parameters, full_path)
    with open(full_path, 'w') as file:
        file.write(result)

def copy_file(src_file: str, dst_file):

    try:
        shutil.copyfile(abs_path(src_file), abs_path(dst_file))
        print(f"File copied successfully from {src_file} to {dst_file}")
    except shutil.SameFileError:
        print("Source and destination files are the same.")
    except FileNotFoundError:
        print(f"Source file {src_file} not found.")
    except Exception as e:
        print(f"An error occurred: {e}")


