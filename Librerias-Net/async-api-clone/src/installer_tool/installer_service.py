import os
import subprocess
import shutil
import glob
import time

from .installer import build_installer, clear_workspace, get_adapter
from library_config_vault import Application
from library_config_vault.util import expand_path, replace_path_sep

from ..dto import AsyncApiType
from ..startup import get_singleton, app as startup_app

app: Application = Application()
from ..utils import generar_folio

default_installer_output = app.get_environment().get_property("folders.default_installer_output")
library_output = app.get_environment().get_property("folders.output")
basepath = app.get_environment().get_property("web.basepath")

s3_client = get_singleton("s3_client")


def generate_installers(
        unit: str,
        domain: str,
        adapter_type: AsyncApiType,
        input_path: str = ".",
        output_path: str = default_installer_output,
        suffix: str = "",
        adapter_version: str = "0.0.1",
        installer_name: str = None,
        host: str = "localhost:9090"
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
    created_zip_path = None
    
    try:
        # Detectar si es proyecto .NET o Java
        library_name = f"library-{adapter_type.value}-{unit}-{domain}"
        if suffix:
            library_name += f"-{suffix}"
        
        library_path = f"{library_output}/{library_name}"
        use_dotnet = os.path.exists(f"{library_path}/{library_name}.csproj") or \
                     any(f.endswith('.csproj') for f in os.listdir(library_path) if os.path.exists(library_path))
        
        if use_dotnet:
            print(f"📦 Empaquetando proyecto .NET desde {library_path}...")
            _package_dotnet_project(library_path, build_path, library_name, adapter_version)
            
            # Verificar que se generaron paquetes NuGet
            nupkgs_in_build_path = [f for f in os.listdir(build_path) if f.endswith('.nupkg')] if os.path.exists(build_path) else []
            if len(nupkgs_in_build_path) == 0:
                raise Exception(
                    f"No se encontraron paquetes NuGet (.nupkg) en {build_path} después de empaquetar.\n"
                    f"📁 Paquetes esperados: {nupkgs_in_build_path}\n"
                    f"💡 El proyecto puede no haberse empaquetado correctamente.\n"
                    f"💡 Verifica que el proyecto se haya generado y compilado con 'dotnet build'."
                )
            
            print(f"✅ Paquetes NuGet generados exitosamente: {nupkgs_in_build_path}")
            
            # Copiar esquemas Avro al directorio temporal antes de crear el instalador
            schemas_path = expand_path(replace_path_sep(app.get_environment().get_property('folders.schemas')))
            if os.path.exists(schemas_path):
                import glob
                import shutil
                avsc_files = glob.glob(os.path.join(schemas_path, "*.avsc"))
                if avsc_files:
                    schemas_dir_in_build = os.path.join(build_path, "schemas")
                    os.makedirs(schemas_dir_in_build, exist_ok=True)
                    print(f"📄 Copiando {len(avsc_files)} esquema(s) Avro al instalador...")
                    for avsc_file in avsc_files:
                        shutil.copy2(avsc_file, schemas_dir_in_build)
                        print(f"   ✅ {os.path.basename(avsc_file)}")
                else:
                    print(f"   ℹ️  No se encontraron esquemas Avro en {schemas_path}")
            else:
                print(f"   ⚠️  Directorio de esquemas no existe: {schemas_path}")
            
            # Copiar appsettings.json al directorio temporal antes de crear el instalador
            appsettings_source = os.path.join(library_path, "appsettings.json")
            if os.path.exists(appsettings_source):
                import shutil
                appsettings_dest = os.path.join(build_path, "appsettings.json")
                shutil.copy2(appsettings_source, appsettings_dest)
                print(f"📄 appsettings.json copiado al instalador: {appsettings_dest}")
            else:
                print(f"   ⚠️  No se encontró appsettings.json en {library_path}")
                print(f"   💡 El appsettings.json se generará durante la instalación si es necesario")
            
            created_zip_path = build_installer(build_path, output_path, installer_name=installer_name, use_dotnet=True)
        else:
            print(f"📦 Copiando JARs desde {library_output} a {build_path}...")
            get_adapter(build_path, unit, domain, suffix, adapter_version, adapter_type)
            
            # Verificar que se copiaron JARs antes de intentar crear el instalador
            jars_in_build_path = [f for f in os.listdir(build_path) if f.endswith('.jar')] if os.path.exists(build_path) else []
            if len(jars_in_build_path) == 0:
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
            created_zip_path = build_installer(build_path, output_path, installer_name=installer_name, use_dotnet=False)
        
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
    
    # Intentar subir a S3 con timeout para evitar bloqueos
    # Verificar si s3_client está disponible
    installer_filename = os.path.basename(path_zip)
    
    if s3_client is None:
        print(f"⚠️  S3Client no está disponible. Generando URL HTTP del servidor.")
        # Generar URL HTTP del servidor Flask
        http_url = f"http://{host}{basepath}/adapters/download/{installer_filename}"
        print(f"   📍 URL de descarga: {http_url}")
        return http_url
    
    print(f"📤 Intentando subir ZIP a S3...")
    success = False
    try:
        success = s3_client.upload_to_s3(path_zip, path_s3)
    except Exception as e:
        print(f"⚠️  Error al intentar subir a S3: {str(e)}")
        success = False
    
    url: str
    if success:
        try:
            print(f"✅ Archivo {path_zip} subido a S3 bucket")
            url = s3_client.get_presigned_url(path_s3)
            print(f"✅ URL de descarga generada")
            return url
        except Exception as e:
            print(f"⚠️  Error al generar URL presignada: {str(e)}")
            # Continuar y devolver URL HTTP del servidor
            success = False
    
    # Si falla la subida a S3, devolver URL HTTP del servidor Flask
    print(f"📁 Usando servidor HTTP (S3 no disponible o falló la subida)")
    http_url = f"http://{host}{basepath}/adapters/download/{installer_filename}"
    print(f"   📍 URL de descarga: {http_url}")
    return http_url

def _package_dotnet_project(library_path, build_path, library_name, version):
    """Empaqueta un proyecto .NET usando dotnet pack"""
    
    os.makedirs(build_path, exist_ok=True)
    
    # Buscar el archivo .csproj en el directorio
    csproj_files = [f for f in os.listdir(library_path) if f.endswith('.csproj')]
    if not csproj_files:
        raise Exception(f"No se encontró archivo .csproj en {library_path}")
    
    csproj_file = os.path.join(library_path, csproj_files[0])
    
    # Limpiar directorios bin/ y obj/ para evitar errores de archivos bloqueados
    print(f"🧹 Limpiando directorios bin/ y obj/ antes de empaquetar...")
    bin_dir = os.path.join(library_path, 'bin')
    obj_dir = os.path.join(library_path, 'obj')
    
    try:
        # Intentar limpiar con dotnet clean primero
        print(f"   🔄 Ejecutando 'dotnet clean'...")
        clean_result = subprocess.run(
            ['dotnet', 'clean', csproj_file, '-c', 'Release'],
            capture_output=True,
            text=True,
            check=False,
            timeout=30
        )
        if clean_result.returncode == 0:
            print(f"   ✅ dotnet clean ejecutado exitosamente")
        else:
            print(f"   ⚠️  dotnet clean falló, intentando limpieza manual...")
    except subprocess.TimeoutExpired:
        print(f"   ⚠️  dotnet clean tardó demasiado, continuando con limpieza manual...")
    except Exception as e:
        print(f"   ⚠️  Error en dotnet clean: {e}, continuando con limpieza manual...")
    
    # Limpieza manual de bin/ y obj/ si existen
    for dir_path in [bin_dir, obj_dir]:
        if os.path.exists(dir_path):
            try:
                print(f"   🗑️  Eliminando {os.path.basename(dir_path)}/...")
                shutil.rmtree(dir_path, ignore_errors=True)
                print(f"   ✅ {os.path.basename(dir_path)}/ eliminado")
            except Exception as e:
                print(f"   ⚠️  No se pudo eliminar {dir_path}: {e}")
                # Intentar esperar un poco y reintentar
                time.sleep(1)
                try:
                    shutil.rmtree(dir_path, ignore_errors=True)
                    print(f"   ✅ {os.path.basename(dir_path)}/ eliminado en segundo intento")
                except:
                    print(f"   ⚠️  No se pudo eliminar {dir_path}, continuando de todas formas...")
    
    # Ejecutar dotnet pack
    try:
        result = subprocess.run(
            ['dotnet', 'pack', csproj_file, '-c', 'Release', '-o', build_path],
            capture_output=True,
            text=True,
            check=False
        )
        
        if result.returncode != 0:
            error_msg = (
                f"Error al empaquetar proyecto .NET:\n"
                f"STDOUT: {result.stdout}\n"
                f"STDERR: {result.stderr}"
            )
            raise Exception(error_msg)
        
        print(f"✅ Proyecto empaquetado exitosamente")
        if result.stdout:
            print(result.stdout)
    except FileNotFoundError:
        raise Exception("dotnet CLI no está instalado. Por favor instala .NET SDK")
    except Exception as e:
        raise Exception(f"Error al empaquetar proyecto .NET: {str(e)}")
