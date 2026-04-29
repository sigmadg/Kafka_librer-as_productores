import glob, os
import shutil

import chevron
from zipfile import ZipFile
from .util.util import replace_path_sep, dot_sep_2_slash, expand_path
from library_config_vault import Application

from ..dto import AsyncApiType

file_path = os.path.realpath(__file__).split(os.sep)
route_size = len(file_path)
file_path = os.sep.join(file_path[:route_size -1])
app: Application = Application()
library_output=app.get_environment().get_property("folders.output")

INSTAll_SH_TEMPLATE = None

template_path = replace_path_sep(f"{file_path}/templates/install.sh.mustache")

with open(template_path, 'r', encoding='utf-8') as template:
    INSTAll_SH_TEMPLATE = template.read()


def build_installer(input_path, output_path, installer_name="installer.zip"):
    original_cwd = os.getcwd()
    
    # Resolver la ruta de salida ANTES de cambiar el directorio de trabajo
    if not os.path.isabs(output_path):
        # Si es relativa, resolverla desde el directorio original
        output_path = os.path.abspath(output_path)
    else:
        output_path = expand_path(replace_path_sep(output_path))
    
    # Asegurar que el directorio de salida exista
    os.makedirs(output_path, exist_ok=True)
    
    try:
        os.chdir(input_path)
        jars = glob.glob("*.jar")
        if len(jars) == 0:
            # Listar contenido del directorio para debugging
            files_in_dir = os.listdir(input_path) if os.path.exists(input_path) else []
            error_msg = (
                f"No hay jars en {input_path}\n"
                f"📁 Contenido del directorio: {files_in_dir}\n"
                f"💡 Esto puede deberse a:\n"
                f"   1. El proyecto no se compiló correctamente\n"
                f"   2. Los JARs no se copiaron al directorio temporal\n"
                f"   3. El directorio de salida configurado no es correcto"
            )
            raise Exception(error_msg)
        archivos = " ".join([file[:-4] for file in jars])

        result = chevron.render(INSTAll_SH_TEMPLATE, {
                'libraries': archivos
        })
        install_sh_path = os.path.join(input_path, "install.sh")
        with open(install_sh_path, 'w', encoding='utf-8', newline='') as file:
            file.write(result)

        # Crear ruta absoluta para el ZIP (ya tenemos output_path como absoluta)
        zip_path = os.path.join(output_path, installer_name)
        
        with ZipFile(zip_path, 'w') as zip:
            for archivo in archivos.split(" "):
                jar_file = f"{archivo}.jar"
                pom_file = f"{archivo}.pom"
                if os.path.exists(jar_file):
                    zip.write(jar_file)
                else:
                    print(f"⚠️  Advertencia: JAR no encontrado: {jar_file}")
                if os.path.exists(pom_file):
                    zip.write(pom_file)
                else:
                    print(f"⚠️  Advertencia: POM no encontrado: {pom_file}")
            zip.write("install.sh")
        
        print(f"✅ ZIP creado exitosamente: {zip_path}")
        return zip_path  # Devolver la ruta del ZIP creado
    finally:
        os.chdir(original_cwd)

def clear_workspace(working_dir):
    os.chdir(working_dir)
    jars = glob.glob("*.jar")
    if len(jars) == 0:
        raise Exception("No jars to clean")

    try:
        os.remove(f"install.sh")
        for file in jars:
            os.remove(f"{file[:-4]}.jar")
            os.remove(f"{file[:-4]}.pom")
    except Exception as e:
        print(f"Error deleting file {e}")

def move_file(source_path, destination_path):
    try:
        shutil.move(source_path, (destination_path))
    except (FileNotFoundError, PermissionError, OSError) as error:
        print(f"An unexpected error occurred: {error}")


def copy_from_maven(files):
    for dest, origin in files.items():
        try:
            shutil.copy(origin, dest)
        except Exception as e:
            print(f"could not copy file {origin} {e}")


def get_files(build_path, group_id="com.gs.ftt", unit=None, domain=None, suffix=None, adapter_version="0.0.1"):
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


def get_adapter(build_path, unit, domain, suffix, version, adapter_type: AsyncApiType):
    adapter_libraries = {
        "group": "com.gs.ftt",
        "artifacts": []
    }
    if adapter_type == AsyncApiType.PRODUCER:
        library = f"library-producer-{unit}-{domain}"

    else:
        library = f"library-consumer-{unit}-{domain}"

    if suffix:
        library += f"-{suffix}"

    adapter_libraries["artifacts"].append({"name": library, "version": version})
    libraries = [
        adapter_libraries
    ]
    get_files_v2(build_path, libraries)
