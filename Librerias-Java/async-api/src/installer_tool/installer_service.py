import os

from .installer import build_installer, clear_workspace, get_adapter
from library_config_vault import Application
from library_config_vault.util import expand_path, replace_path_sep

from ..dto import AsyncApiType
from ..startup import get_singleton

app: Application = Application()
from ..utils import generar_folio

default_installer_output = app.get_environment().get_property("folders.default_installer_output")
library_output = app.get_environment().get_property("folders.output")


s3_client = get_singleton("s3_client")


def generate_installers(
        unit: str,
        domain: str,
        adapter_type: AsyncApiType,
        input_path: str = ".",
        output_path: str = default_installer_output,
        suffix: str = "",
        adapter_version: str = "0.0.1",
        installer_name: str = None
):
    if installer_name is None:
        installer_name = f"installer-{unit}-{domain}.zip"

    build_path = input_path

    original_working_directory = os.getcwd()

    if build_path == '.':
        build_path = "/tmp/installer"
        os.makedirs(build_path, exist_ok=True)

    # Resolver la ruta de salida ANTES de cambiar cualquier directorio
    # Esto es crítico porque build_installer cambia el directorio de trabajo
    # Usar expand_path para manejar rutas de Windows en Linux
    output_path = expand_path(replace_path_sep(output_path))
    if not os.path.isabs(output_path):
        output_path = os.path.abspath(output_path)
    
    # Asegurar que el directorio de salida exista
    os.makedirs(output_path, exist_ok=True)
    
    path_zip = os.path.join(output_path, installer_name)
    path_s3 = f"adaptadores/{installer_name}"
    
    try:
        print(f"📦 Copiando JARs desde {library_output} a {build_path}...")
        get_adapter(build_path, unit, domain, suffix, adapter_version, adapter_type)
        
        # Verificar que se copiaron JARs antes de intentar crear el instalador
        jars_in_build_path = [f for f in os.listdir(build_path) if f.endswith('.jar')] if os.path.exists(build_path) else []
        if len(jars_in_build_path) == 0:
            library_name = f"library-{adapter_type.value}-{unit}-{domain}"
            if suffix:
                library_name += f"-{suffix}"
            expected_jar_path = f"{library_output}/{library_name}/target/{library_name}-{adapter_version}.jar"
            raise Exception(
                f"No se encontraron JARs en {build_path} después de copiar.\n"
                f"📁 JARs esperados en build_path: {jars_in_build_path}\n"
                f"📁 Ruta esperada del JAR: {expected_jar_path}\n"
                f"📁 Directorio de salida configurado: {library_output}\n"
                f"💡 El proyecto puede no haberse compilado correctamente.\n"
                f"💡 Verifica que el proyecto se haya generado y compilado con Maven."
            )
        
        print(f"✅ JARs copiados exitosamente: {jars_in_build_path}")
        created_zip_path = build_installer(build_path, output_path, installer_name=installer_name)
        clear_workspace(build_path)
    except Exception as e:
        os.chdir(original_working_directory)
        # Re-lanzar la excepción con contexto adicional
        raise Exception(f"Error al generar instalador: {str(e)}")
    finally:
        os.chdir(original_working_directory)

    # Usar la ruta devuelta por build_installer o la esperada
    if created_zip_path and os.path.exists(created_zip_path):
        path_zip = created_zip_path
        print(f"✅ ZIP encontrado en: {path_zip}")
    elif not os.path.exists(path_zip):
        # Buscar el ZIP en ubicaciones alternativas
        alt_paths = [
            os.path.join("/tmp/installer", "output", installer_name),
            os.path.join(build_path, "output", installer_name),
        ]
        found = False
        for alt_path in alt_paths:
            if os.path.exists(alt_path):
                path_zip = alt_path
                print(f"✅ ZIP encontrado en ubicación alternativa: {path_zip}")
                found = True
                break
        
        if not found:
            raise RuntimeError(f"El archivo ZIP no se creó. Buscado en: {path_zip} y ubicaciones alternativas: {alt_paths}")
    
    success = s3_client.upload_to_s3(path_zip, path_s3)
    url: str
    if success:
        print(f"File {path_zip} uploaded to s3 bucket")
        return s3_client.get_presigned_url(path_s3)
    else:
        # Si falla la subida a S3, devolver la ruta local como alternativa
        print(f"⚠️  Advertencia: No se pudo subir el archivo a S3, pero el ZIP se creó correctamente en: {path_zip}")
        return f"file://{path_zip}"
