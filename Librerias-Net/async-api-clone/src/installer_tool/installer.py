"""Módulo principal para construcción de instaladores"""
import os

from .util.util import replace_path_sep, dot_sep_2_slash, expand_path
from .java_installer import build_installer_java
from .dotnet_installer import build_installer_dotnet
from .installer_utils import (
    clear_workspace,
    move_file,
    copy_from_maven,
    get_files,
    get_files_v2
)
from ..dto import AsyncApiType

from library_config_vault import Application

app: Application = Application()
library_output = expand_path(replace_path_sep(app.get_environment().get_property("folders.output")))


def build_installer(input_path, output_path, installer_name="installer.zip", use_dotnet=False):
    """Función principal para construir instaladores
    
    Args:
        input_path: Directorio donde están los archivos a empaquetar
        output_path: Directorio donde se guardará el ZIP
        installer_name: Nombre del archivo ZIP
        use_dotnet: Si es True, genera instalador para .NET, si es False, para Java/Maven
    
    Returns:
        Ruta completa del archivo ZIP generado
    """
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
        
        if use_dotnet:
            return build_installer_dotnet(input_path, output_path, installer_name)
        else:
            return build_installer_java(input_path, output_path, installer_name)
    finally:
        os.chdir(original_cwd)


def get_adapter(build_path, unit, domain, suffix, version, adapter_type: AsyncApiType):
    """Obtiene archivos del adaptador generado
    
    Args:
        build_path: Directorio donde se copiarán los archivos
        unit: Unidad del adaptador
        domain: Dominio del adaptador
        suffix: Sufijo opcional
        version: Versión del adaptador
        adapter_type: Tipo de adaptador (PRODUCER o CONSUMER)
    
    Returns:
        Lista de rutas de archivos JAR copiados
    """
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
    return get_files_v2(build_path, libraries)
