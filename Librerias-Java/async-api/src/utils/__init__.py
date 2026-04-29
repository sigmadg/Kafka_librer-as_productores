from .AppLogger import app_logger, AppLogger
from .folio import generar_folio
from .tools_schema import *
import os
import re
from ..constants import BASE_PACKAGE_CONSUMER, BASE_PACKAGE_PRODUCER, PATH_SEP

CAMMEL_PATTERN = re.compile(r'(?<!^)(?=[A-Z])')


def replace_path_sep(path):
    return path.replace('/', PATH_SEP)


BASE_PACKAGE_SELECTOR = {
    'consumer': BASE_PACKAGE_CONSUMER,
    'producer': BASE_PACKAGE_PRODUCER,
}


def get_package(unidad_negocio, dominio, is_folder=False, **kwargs):
    package_list = BASE_PACKAGE_SELECTOR[kwargs.get("template")].split(".")
    package_list.extend(unidad_negocio.split("-"))
    package_list.extend(dominio.split("-"))

    join_char = "."
    if is_folder:
        join_char = os.path.sep

    return join_char.join(package_list)


def kebab_to_cammel(input):
    return "".join(x.capitalize() for x in input.split("-"))


def cammel_to_kebab(input):
    return CAMMEL_PATTERN.sub('-', input).lower()


def copytree(src, dst, symlinks=False, ignore=None):
    if not os.path.exists(dst):
        os.makedirs(dst)
    for item in os.listdir(src):
        s = os.path.join(src, item)
        d = os.path.join(dst, item)
        if os.path.isdir(s):
            copytree(s, d, symlinks, ignore)
        else:
            if not os.path.exists(d) or os.stat(s).st_mtime - os.stat(d).st_mtime > 1:
                shutil.copy2(s, d)


def kebab_dot_sep(input):
    return ".".join(input.lower().split("-"))


def create_folders(path):
    base_package = os.path.abspath(path)
    os.makedirs(base_package, exist_ok=True)


def expand_path(path):
    end = path[-1]
    if end == '\\' or end == '/':
        return os.path.abspath(path) + PATH_SEP
    return os.path.abspath(path)

def abs_path(path):
    return os.path.abspath(replace_path_sep(path))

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

def get_jdk_environment(jdk):
    jdk_map = {
        "21": "JAVA_21",
        "17":  "JAVA_17"
    }
    jdk_var = jdk_map.get(jdk)
    variables = os.environ.copy()
    variables["PATH"] = variables["PATH"].replace(variables["JAVA_HOME"], variables[jdk_var])
    variables["JAVA_HOME"] = variables[jdk_var]
    return variables
