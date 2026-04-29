import os
import re
from ..constants import BASE_PACKAGE_CONSUMER, BASE_PACKAGE_PRODUCER, PATH_SEP
import shutil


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

def dot_sep_2_slash(input: str):
    return PATH_SEP.join(input.split("."))

def expand_path(path):
    start = path[0]
    expand = os.path.abspath
    if start == "~":
        expand = os.path.expanduser

    end = path[-1]
    if end == '\\' or end == '/':
        return expand(path) + PATH_SEP
    return expand(path)
