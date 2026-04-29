"""Instalador para proyectos .NET"""
import glob
import os

from zipfile import ZipFile
from .util.util import replace_path_sep, expand_path
from .script_generators import generate_build_scripts, generate_run_scripts
from .dotnet_install_script_generator import generate_dotnet_install_script
from .dotnet_readme_generator import generate_dotnet_readme
from library_config_vault import Application

app: Application = Application()
library_output = expand_path(replace_path_sep(app.get_environment().get_property("folders.output")))


def build_installer_dotnet(input_path, output_path, installer_name):
    """Construye instalador para proyectos .NET"""
    nupkgs = glob.glob("*.nupkg")
    if len(nupkgs) == 0:
        # Listar contenido del directorio para debugging
        files_in_dir = os.listdir(input_path) if os.path.exists(input_path) else []
        error_msg = (
            f"No hay paquetes NuGet (.nupkg) en {input_path}\n"
            f"📁 Contenido del directorio: {files_in_dir}\n"
            f"💡 Esto puede deberse a:\n"
            f"   1. El proyecto no se empaquetó correctamente con 'dotnet pack'\n"
            f"   2. Los paquetes no se copiaron al directorio temporal\n"
            f"   3. El directorio de salida configurado no es correcto"
        )
        raise Exception(error_msg)
    
    # Generar script de instalación para NuGet
    install_script = generate_dotnet_install_script(nupkgs)
    
    # Validar que el script no contenga código Python del archivo fuente (bug de comillas triples mal cerradas)
    # NOTA: 'import os', 'import json', 'import sys' son normales porque están en bloques heredoc de Python
    # NOTA: 'printf' seguido de keywords es normal porque son comandos bash que generan código Python
    # NOTA: 'class ' no se incluye porque es común en C#, Java, TypeScript, etc. dentro de heredocs
    # Solo buscamos keywords que NO deberían estar en el script bash, ni siquiera en heredocs
    python_keywords = ['import glob', 'import re', 'def ', 'from ', 'if __name__']
    for keyword in python_keywords:
        if keyword in install_script:
            # Verificar que no esté dentro de un bloque heredoc (lo cual sería normal)
            # Si está fuera de un heredoc, es un bug real
            lines = install_script.split('\n')
            in_heredoc = False
            heredoc_end_token = None  # Token que cierra el heredoc actual (EOF, PYEOF, OPEOF, etc.)
            
            for i, line in enumerate(lines):
                # Detectar inicio de heredoc: cualquier << seguido de un token
                # Ejemplos: << EOF, << 'PYEOF', << "OPEOF", <<'TREOF', etc.
                # Solo detectar si no estamos ya dentro de un heredoc (heredocs anidados no son comunes en bash)
                if not in_heredoc and ("<<'" in line or '<<"' in line or " << " in line):
                    # Extraer el token del heredoc
                    # Buscar patrones como: << 'TOKEN', << "TOKEN", << TOKEN
                    import re as regex_module
                    # Patrón para detectar << seguido de comillas opcionales y un token
                    heredoc_pattern = regex_module.search(r'<<\s*[\'"]?(\w+)[\'"]?', line)
                    if heredoc_pattern:
                        heredoc_end_token = heredoc_pattern.group(1)
                        in_heredoc = True
                
                # Detectar fin de heredoc: línea que es exactamente el token (sin espacios o con espacios al inicio)
                if in_heredoc and heredoc_end_token and line.strip() == heredoc_end_token:
                    in_heredoc = False
                    heredoc_end_token = None
                
                # Si encontramos la keyword fuera de un heredoc, verificar si es parte de un printf (válido)
                if keyword in line and not in_heredoc:
                    # Ignorar si está dentro de un printf (es código bash válido que genera Python)
                    # Ejemplo: printf 'import re\n' o printf "import re\n"
                    # Simplificación: si la línea contiene printf y la keyword, es válido
                    if "printf" in line and keyword in line:
                        # Verificar que printf viene antes de la keyword (no al revés)
                        printf_pos = line.find("printf")
                        keyword_pos = line.find(keyword)
                        if printf_pos >= 0 and keyword_pos > printf_pos:
                            continue
                    # Ignorar si está dentro de un echo (es código bash válido)
                    if "echo" in line and keyword in line:
                        echo_pos = line.find("echo")
                        keyword_pos = line.find(keyword)
                        if echo_pos >= 0 and keyword_pos > echo_pos:
                            continue
                    # Si llegamos aquí, es un problema real
                    error_msg = (
                        f"BUG DETECTADO: El script bash generado contiene código Python del archivo fuente.\n"
                        f"Palabra clave encontrada: '{keyword}' en línea {i+1} (fuera de bloques heredoc y printf/echo)\n"
                        f"Esto indica que hay comillas triples mal cerradas en generate_dotnet_install_script().\n"
                        f"Revisa las comillas triples en la función.\n"
                        f"Contexto: {line[:100]}"
                    )
                    raise Exception(error_msg)
    
    install_sh_path = os.path.join(input_path, "install.sh")
    with open(install_sh_path, 'w', encoding='utf-8', newline='') as file:
        file.write(install_script)
    
    # Hacer el script ejecutable
    os.chmod(install_sh_path, 0o755)
    
    # Generar README con instrucciones
    readme_content = generate_dotnet_readme(nupkgs)
    readme_path = os.path.join(input_path, "README.md")
    with open(readme_path, 'w', encoding='utf-8') as file:
        file.write(readme_content)
    
    # Obtener rutas de esquemas desde la configuración
    # NOTA: Los modelos NO se incluyen en el ZIP porque están compilados en el .nupkg
    # Los modelos se generan cuando se compila la librería, no cuando se ejecuta el proyecto
    schemas_path = expand_path(replace_path_sep(app.get_environment().get_property('folders.schemas')))
    print(f"📁 Ruta de esquemas configurada: {schemas_path}")
    
    # Buscar la librería generada solo para referencia (no para copiar modelos)
    library_path = None
    installer_base = installer_name.replace('.zip', '').replace('installer-', '')
    parts = installer_base.split('-')
    
    if len(parts) >= 2:
        unit = parts[0]
        domain = '-'.join(parts[1:])
        # Buscar tanto producer como consumer
        for adapter_type in ['producer', 'consumer']:
            library_name = f"library-{adapter_type}-{unit}-{domain}"
            library_path = os.path.join(library_output, library_name)
            if os.path.exists(library_path):
                print(f"   ✅ Librería encontrada: {library_path}")
                break
    
    # Crear ruta absoluta para el ZIP
    zip_path = os.path.join(output_path, installer_name)
    
    with ZipFile(zip_path, 'w') as zip:
        # Agregar paquetes NuGet
        for nupkg in nupkgs:
            zip.write(nupkg)
        
        # Agregar script de instalación
        zip.write("install.sh")
        
        # Agregar README si existe
        if os.path.exists("README.md"):
            zip.write("README.md")
        
        # Agregar esquemas Avro si existen
        print(f"🔍 Verificando esquemas Avro...")
        avsc_files = []
        
        # PRIMERO: Buscar en el directorio temporal (donde se copiaron los esquemas)
        schemas_dir_in_build = os.path.join(input_path, "schemas")
        if os.path.exists(schemas_dir_in_build):
            avsc_files = glob.glob(os.path.join(schemas_dir_in_build, "*.avsc"))
            if avsc_files:
                print(f"   📄 Encontrados {len(avsc_files)} esquema(s) en el directorio temporal: {schemas_dir_in_build}")
        
        # SEGUNDO: Si no se encontraron, buscar en el directorio configurado
        if not avsc_files and os.path.exists(schemas_path):
            avsc_files = glob.glob(os.path.join(schemas_path, "*.avsc"))
            if avsc_files:
                print(f"   📄 Encontrados {len(avsc_files)} esquema(s) en {schemas_path}")
        
        # TERCERO: Si no se encontraron, buscar en la librería
        if not avsc_files and library_path and os.path.exists(library_path):
            print(f"   🔍 Buscando esquemas en la librería: {library_path}")
            avsc_files = glob.glob(os.path.join(library_path, "**", "*.avsc"), recursive=True)
            if avsc_files:
                print(f"   📄 Encontrados {len(avsc_files)} esquema(s) en la librería")
        
        # Agregar esquemas al ZIP si se encontraron
        if avsc_files:
            print(f"📄 Agregando {len(avsc_files)} esquema(s) Avro al ZIP...")
            for avsc_file in avsc_files:
                # Si el archivo está en el directorio temporal, usar ruta relativa
                if schemas_dir_in_build in avsc_file:
                    zip.write(avsc_file, os.path.join("schemas", os.path.basename(avsc_file)))
                else:
                    zip.write(avsc_file, os.path.join("schemas", os.path.basename(avsc_file)))
                print(f"   ✅ {os.path.basename(avsc_file)}")
        else:
            print(f"   ℹ️  No se encontraron archivos .avsc")
            print(f"   💡 Directorios buscados:")
            print(f"      - {schemas_dir_in_build}")
            print(f"      - {schemas_path}")
            if library_path:
                print(f"      - {library_path}")
        
        # Agregar archivos fuente C# si existen en la librería generada
        print(f"🔍 Verificando archivos fuente C#...")
        source_files = []
        
        if library_path and os.path.exists(library_path):
            # Buscar archivos .cs en la estructura src/com/gs/ftt/...
            src_path = os.path.join(library_path, "src")
            if os.path.exists(src_path):
                source_files = glob.glob(os.path.join(src_path, "**", "*.cs"), recursive=True)
                if source_files:
                    print(f"   📄 Encontrados {len(source_files)} archivo(s) fuente C# en la librería")
        
        # Agregar archivos fuente al ZIP si se encontraron
        if source_files:
            print(f"📄 Agregando {len(source_files)} archivo(s) fuente C# al ZIP...")
            for cs_file in source_files:
                # Calcular ruta relativa desde src/
                rel_path = os.path.relpath(cs_file, os.path.join(library_path, "src"))
                zip_path_in_zip = os.path.join("src", rel_path)
                zip.write(cs_file, zip_path_in_zip)
                print(f"   ✅ {rel_path}")
        else:
            print(f"   ℹ️  No se encontraron archivos fuente C# en la librería")
            if library_path:
                print(f"   💡 Ruta buscada: {library_path}/src")
        
        # Agregar carpeta completa de la librería al ZIP
        print(f"🔍 Verificando carpeta completa de la librería...")
        if library_path and os.path.exists(library_path):
            print(f"📁 Agregando carpeta completa de la librería al ZIP...")
            library_folder_name = os.path.basename(library_path)
            
            # Agregar todos los archivos de la librería al ZIP, preservando estructura
            files_added = 0
            for root, dirs, files in os.walk(library_path):
                # Excluir bin/, obj/, .git/, node_modules/, etc.
                dirs[:] = [d for d in dirs if d not in ['bin', 'obj', '.git', 'node_modules', '__pycache__', '.vs', '.idea']]
                
                for file in files:
                    # Excluir archivos temporales y de build
                    if file.endswith(('.pdb', '.cache', '.log', '.tmp', '.user', '.suo')):
                        continue
                    
                    file_path = os.path.join(root, file)
                    # Calcular ruta relativa desde library_path
                    rel_path = os.path.relpath(file_path, library_path)
                    # Ruta en el ZIP: library/{library_folder_name}/{rel_path}
                    zip_path_in_zip = os.path.join("library", library_folder_name, rel_path)
                    
                    try:
                        zip.write(file_path, zip_path_in_zip)
                        files_added += 1
                    except Exception as e:
                        print(f"   ⚠️  Error al agregar {rel_path}: {e}")
            
            if files_added > 0:
                print(f"   ✅ Carpeta completa de la librería agregada: library/{library_folder_name}/ ({files_added} archivo(s))")
            else:
                print(f"   ⚠️  No se agregaron archivos de la librería al ZIP")
        else:
            print(f"   ℹ️  No se encontró la carpeta de la librería para agregar al ZIP")
            if library_path:
                print(f"   💡 Ruta esperada: {library_path}")
        
        # PARCHE 3: Verificar que el ZIP incluya al menos un .csproj antes de cerrar
        print(f"🔍 Verificando que el ZIP incluya archivos .csproj...")
        csproj_in_zip = False
        if library_path and os.path.exists(library_path):
            # Buscar .csproj en la librería antes de agregar al ZIP
            csproj_files = glob.glob(os.path.join(library_path, "*.csproj"))
            if csproj_files:
                csproj_in_zip = True
                print(f"   ✅ Encontrado(s) {len(csproj_files)} archivo(s) .csproj en la librería:")
                for csproj in csproj_files:
                    print(f"      - {os.path.basename(csproj)}")
            else:
                # Buscar recursivamente
                csproj_files = glob.glob(os.path.join(library_path, "**", "*.csproj"), recursive=True)
                if csproj_files:
                    csproj_in_zip = True
                    print(f"   ✅ Encontrado(s) {len(csproj_files)} archivo(s) .csproj en la librería (recursivo):")
                    for csproj in csproj_files[:5]:
                        rel_path = os.path.relpath(csproj, library_path)
                        print(f"      - {rel_path}")
        
        if not csproj_in_zip:
            error_msg = (
                f"❌ ERROR: No se encontró ningún archivo .csproj en la librería antes de crear el ZIP.\n"
                f"   📁 Ruta de la librería: {library_path}\n"
                f"   💡 El instalador requiere el archivo .csproj para funcionar correctamente.\n"
                f"   💡 Verifica que la librería se haya generado correctamente con su .csproj."
            )
            raise Exception(error_msg)
        
        # Agregar appsettings.json si existe en la librería
        print(f"🔍 Verificando appsettings.json...")
        appsettings_path = None
        
        # PRIMERO: Buscar en el directorio temporal (input_path)
        appsettings_in_input = os.path.join(input_path, "appsettings.json")
        if os.path.exists(appsettings_in_input):
            appsettings_path = appsettings_in_input
            print(f"   📄 Encontrado appsettings.json en el directorio temporal: {appsettings_in_input}")
        
        # SEGUNDO: Si no se encontró, buscar en la librería generada
        if not appsettings_path and library_path and os.path.exists(library_path):
            appsettings_in_library = os.path.join(library_path, "appsettings.json")
            if os.path.exists(appsettings_in_library):
                appsettings_path = appsettings_in_library
                print(f"   📄 Encontrado appsettings.json en la librería: {appsettings_in_library}")
        
        # Agregar appsettings.json al ZIP si se encontró
        if appsettings_path:
            print(f"📄 Agregando appsettings.json al ZIP...")
            zip.write(appsettings_path, "appsettings.json")
            print(f"   ✅ appsettings.json agregado al ZIP")
        else:
            print(f"   ⚠️  No se encontró appsettings.json")
            print(f"   💡 Directorios buscados:")
            print(f"      - {appsettings_in_input}")
            if library_path:
                print(f"      - {os.path.join(library_path, 'appsettings.json')}")
        
        # Agregar carpetas build/ y run/ con scripts y archivos README
        print(f"📁 Creando carpetas build/ y run/ en el ZIP...")
        
        # Carpeta build/ - para scripts y archivos de compilación
        build_readme = """# 📦 Carpeta build/

Esta carpeta contiene scripts útiles para compilar el proyecto.

## 📋 Scripts incluidos:

- `build.sh` - Script principal para compilar el proyecto
- `pre-build.sh` - Script ejecutado antes de compilar (puedes personalizarlo)
- `post-build.sh` - Script ejecutado después de compilar (puedes personalizarlo)

## 🚀 Uso:

```bash
# Compilar el proyecto
./build/build.sh

# O ejecutar pasos individuales
./build/pre-build.sh
dotnet build
./build/post-build.sh
```

## ✏️ Personalización:

Puedes editar estos scripts según tus necesidades. Son plantillas que puedes modificar.
"""
        zip.writestr("build/README.md", build_readme)
        
        # Generar scripts de build
        build_scripts = generate_build_scripts()
        for script_name, script_content in build_scripts.items():
            zip.writestr(f"build/{script_name}", script_content)
            print(f"   ✅ Script build/{script_name} agregado al ZIP")
        
        print(f"   ✅ Carpeta build/ creada con {len(build_scripts)} scripts y README.md")
        
        # Carpeta run/ - para scripts y archivos de ejecución
        run_readme = """# 🚀 Carpeta run/

Esta carpeta contiene scripts útiles para ejecutar el proyecto.

## 📋 Scripts incluidos:

- `run.sh` - Script para ejecutar en modo desarrollo
- `start.sh` - Script para iniciar el servicio/aplicación
- `stop.sh` - Script para detener el servicio (si está corriendo en background)

## 🚀 Uso:

```bash
# Ejecutar en modo desarrollo
./run/run.sh

# Iniciar el servicio
./run/start.sh

# Detener el servicio (si está corriendo)
./run/stop.sh
```

## ✏️ Personalización:

Puedes editar estos scripts según tus necesidades. Son plantillas que puedes modificar.
"""
        zip.writestr("run/README.md", run_readme)
        
        # Generar scripts de run
        run_scripts = generate_run_scripts()
        for script_name, script_content in run_scripts.items():
            zip.writestr(f"run/{script_name}", script_content)
            print(f"   ✅ Script run/{script_name} agregado al ZIP")
        
        print(f"   ✅ Carpeta run/ creada con {len(run_scripts)} scripts y README.md")
    
    print(f"✅ ZIP creado exitosamente: {zip_path}")
    return zip_path

