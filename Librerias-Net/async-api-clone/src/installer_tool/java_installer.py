"""Instalador para proyectos Java/Maven"""
import glob
import os

import chevron
from zipfile import ZipFile
from .util.util import replace_path_sep, expand_path

# Cargar template de install.sh para Java
file_path = os.path.realpath(__file__).split(os.sep)
route_size = len(file_path)
file_path = os.sep.join(file_path[:route_size -1])
template_path = replace_path_sep(f"{file_path}/templates/install.sh.mustache")

INSTALL_SH_TEMPLATE = None
with open(template_path, 'r', encoding='utf-8') as template:
    INSTALL_SH_TEMPLATE = template.read()


def build_installer_java(input_path, output_path, installer_name):
    """Construye instalador para proyectos Java/Maven"""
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

    result = chevron.render(INSTALL_SH_TEMPLATE, {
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
    return zip_path

