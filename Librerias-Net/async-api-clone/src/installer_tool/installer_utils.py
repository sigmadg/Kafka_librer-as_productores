"""Utilidades compartidas para el sistema de instaladores"""
import glob
import os
import shutil

from .util.util import replace_path_sep, dot_sep_2_slash, expand_path
from library_config_vault import Application

app: Application = Application()
library_output = expand_path(replace_path_sep(app.get_environment().get_property("folders.output")))


def clear_workspace(working_dir):
    """Limpia archivos temporales del workspace"""
    os.chdir(working_dir)
    jars = glob.glob("*.jar")
    nupkgs = glob.glob("*.nupkg")
    
    if len(jars) == 0 and len(nupkgs) == 0:
        raise Exception("No hay archivos para limpiar (ni JARs ni NuGet packages)")

    try:
        if os.path.exists("install.sh"):
            os.remove("install.sh")
        
        # Limpiar JARs y POMs
        for file in jars:
            os.remove(f"{file[:-4]}.jar")
            if os.path.exists(f"{file[:-4]}.pom"):
                os.remove(f"{file[:-4]}.pom")
        
        # Limpiar paquetes NuGet
        for file in nupkgs:
            os.remove(file)
    except Exception as e:
        print(f"Error deleting file {e}")


def move_file(source_path, destination_path):
    """Mueve un archivo de origen a destino"""
    try:
        shutil.move(source_path, (destination_path))
    except (FileNotFoundError, PermissionError, OSError) as error:
        print(f"An unexpected error occurred: {error}")


def copy_from_maven(files):
    """Copia archivos desde Maven"""
    for dest, origin in files.items():
        try:
            shutil.copy(origin, dest)
        except Exception as e:
            print(f"could not copy file {origin} {e}")


def get_files(build_path, group_id="com.gs.ftt", unit=None, domain=None, suffix=None, adapter_version="0.0.1"):
    """Obtiene rutas de archivos JAR y POM para producer y consumer"""
    library_producer = f"library-producer-{unit}-{domain}"
    library_consumer = f"library-consumer-{unit}-{domain}"

    if suffix:
        library_producer += f"-{suffix}"
        library_consumer += f"-{suffix}"

    return {
        expand_path(f"{build_path}/{library_producer}-{adapter_version}.jar"): expand_path(replace_path_sep(f'~/.m2/repository/{dot_sep_2_slash(group_id)}/{library_producer}/{adapter_version}/{library_producer}-{adapter_version}.jar')),
        expand_path(f"{build_path}/{library_consumer}-{adapter_version}.jar"): expand_path(replace_path_sep(f'~/.m2/repository/{dot_sep_2_slash(group_id)}/{library_consumer}/{adapter_version}/{library_consumer}-{adapter_version}.jar')),
        expand_path(f"{build_path}/{library_producer}-{adapter_version}.pom"): expand_path(replace_path_sep(f'~/.m2/repository/{dot_sep_2_slash(group_id)}/{library_producer}/{adapter_version}/{library_producer}-{adapter_version}.pom')),
        expand_path(f"{build_path}/{library_consumer}-{adapter_version}.pom"): expand_path(replace_path_sep(f'~/.m2/repository/{dot_sep_2_slash(group_id)}/{library_consumer}/{adapter_version}/{library_consumer}-{adapter_version}.pom'))
    }


def get_files_v2(path, libraries):
    """Obtiene y copia archivos JAR y POM desde las librerías generadas"""
    # Asegurar que el directorio de destino exista
    os.makedirs(path, exist_ok=True)
    
    jars_copied = []
    errors = []
    
    for library in libraries:
        group = library["group"]
        for artifact in library["artifacts"]:
            name = artifact["name"]
            version = artifact["version"]

            path_library=f"{library_output}/{name}"
            pom_path = expand_path(f"{path_library}/pom.xml")
            jar_path = expand_path(f"{path_library}/target/{name}-{version}.jar")
            
            # Verificar que el directorio de la librería exista
            if not os.path.exists(path_library):
                error_msg = f"❌ El directorio de la librería no existe: {path_library}"
                print(error_msg)
                errors.append(error_msg)
                continue
            
            # Copiar POM si existe
            pom_dest = os.path.join(path, f"{name}-{version}.pom")
            if os.path.exists(pom_path):
                try:
                    shutil.copy(pom_path, pom_dest)
                    print(f"✅ POM copiado: {pom_path} -> {pom_dest}")
                except Exception as e:
                    error_msg = f"❌ Error al copiar POM: {e}"
                    print(error_msg)
                    errors.append(error_msg)
            else:
                error_msg = f"⚠️  Advertencia: POM no encontrado en {pom_path}"
                print(error_msg)
                errors.append(error_msg)
            
            # Copiar JAR si existe
            jar_dest = os.path.join(path, f"{name}-{version}.jar")
            if os.path.exists(jar_path):
                try:
                    shutil.copy(jar_path, jar_dest)
                    print(f"✅ JAR copiado: {jar_path} -> {jar_dest}")
                    jars_copied.append(jar_dest)
                except Exception as e:
                    error_msg = f"❌ Error al copiar JAR: {e}"
                    print(error_msg)
                    errors.append(error_msg)
            else:
                error_msg = f"❌ JAR no encontrado en {jar_path}"
                print(error_msg)
                print(f"   📍 Ruta esperada: {jar_path}")
                print(f"   📍 Directorio de la librería: {path_library}")
                print(f"   📍 Directorio de salida configurado: {library_output}")
                print(f"   💡 El proyecto puede no haberse compilado correctamente.")
                print(f"   💡 Puedes compilarlo manualmente ejecutando:")
                print(f"      cd {path_library}")
                print(f"      mvn clean install")
                errors.append(error_msg)
    
    # Si no se copió ningún JAR, lanzar excepción con mensaje detallado
    if len(jars_copied) == 0:
        error_details = "\n".join(errors) if errors else "No se encontraron JARs para copiar"
        raise Exception(
            f"No hay jars en {path}. "
            f"Detalles:\n{error_details}\n\n"
            f"💡 Solución: Asegúrate de que el proyecto se haya compilado correctamente con 'mvn clean install'"
        )
    
    return jars_copied

