import os
import re
import shutil
import sys
from .constants import BASE_PACKAGE_CONSUMER, BASE_PACKAGE_PRODUCER, PATH_SEP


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
    # Detectar y manejar rutas de Windows en Linux (ej: E:/path/to/file)
    if sys.platform != 'win32' and len(path) >= 2 and path[1] == ':' and path[0].isalpha():
        # Es una ruta de Windows (ej: E:/...), convertir a ruta relativa
        # Extraer solo la parte después de la letra de unidad
        path_parts = path.split(':', 1)
        if len(path_parts) == 2:
            # Convertir E:/Desarrollos/DataStreaming/... a ./output/Desarrollos/DataStreaming/...
            # Usar un directorio relativo al proyecto
            base_dir = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
            clean_path = path_parts[1].lstrip('/\\').replace('\\', '/')
            path = os.path.join(base_dir, 'output', clean_path)
            # Crear el directorio si no existe
            os.makedirs(os.path.dirname(path) if not path.endswith('/') else path, exist_ok=True)
    
    if not path:
        return os.path.abspath('.')
    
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
    variables = os.environ.copy()
    jdk_path = None

    # 1. Try specific JAVA_XX environment variable
    jdk_var_name = f"JAVA_{jdk}"
    if jdk_var_name in variables:
        jdk_path = variables[jdk_var_name]
        print(f"✓ Usando JDK desde variable de entorno: {jdk_var_name}={jdk_path}")
    # 2. If not found, try JAVA_HOME
    elif "JAVA_HOME" in variables:
        jdk_path = variables["JAVA_HOME"]
        print(f"✓ Usando JDK desde JAVA_HOME: {jdk_path}")
    # 3. If still not found, try to locate java executable
    else:
        try:
            java_executable = shutil.which("java")
            if java_executable:
                # Get the JAVA_HOME from the java executable path
                # e.g., /usr/bin/java -> /usr/lib/jvm/java-XX-openjdk-amd64
                java_bin_dir = os.path.dirname(java_executable)
                # Common parent directory for JDK installations
                java_home_candidate = os.path.abspath(os.path.join(java_bin_dir, os.pardir, os.pardir))
                # Check if it looks like a JDK home
                if os.path.exists(os.path.join(java_home_candidate, "bin", "java")):
                    jdk_path = java_home_candidate
                    print(f"✓ JDK detectado automáticamente desde 'which java': {jdk_path}")
                else:
                    # Fallback for other common installations
                    common_jdk_paths = [
                        f"/usr/lib/jvm/java-{jdk}-openjdk-amd64",
                        f"/usr/lib/jvm/jdk-{jdk}",
                        f"/opt/jdk-{jdk}"
                    ]
                    for path in common_jdk_paths:
                        if os.path.exists(os.path.join(path, "bin", "java")):
                            jdk_path = path
                            print(f"✓ JDK encontrado en ruta común: {jdk_path}")
                            break
        except Exception as e:
            print(f"⚠️  Error al intentar detectar JDK automáticamente: {e}")

    if jdk_path:
        # Update PATH to prioritize the detected JDK
        current_path = variables.get("PATH", "")
        # Remove any existing JAVA_HOME from PATH to avoid conflicts
        path_components = [p for p in current_path.split(os.pathsep) if "java" not in p.lower()]
        variables["PATH"] = os.pathsep.join([os.path.join(jdk_path, "bin")] + path_components)
        variables["JAVA_HOME"] = jdk_path
        print(f"   JAVA_HOME establecido a: {variables['JAVA_HOME']}")
        print(f"   PATH actualizado")
    else:
        print(f"❌ No se pudo determinar la ruta del JDK {jdk}. Usando el entorno actual.")
        # If no specific JDK path is found, ensure JAVA_HOME is at least present if it was before
        if "JAVA_HOME" not in variables and "JAVA_HOME" in os.environ:
            variables["JAVA_HOME"] = os.environ["JAVA_HOME"]

    return variables
