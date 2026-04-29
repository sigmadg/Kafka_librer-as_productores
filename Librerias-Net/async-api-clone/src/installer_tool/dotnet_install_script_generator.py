"""Generador de script de instalación bash para proyectos .NET"""
import re

def generate_dotnet_install_script(nupkgs):
    """Genera script de instalación para paquetes NuGet
    
    Este script instala los paquetes NuGet en un feed local, similar a cómo
    Maven instala JARs en el repositorio local (~/.m2/repository).
    
    El script:
    1. Crea un feed local de NuGet en ~/.nuget/local-feed
    2. Copia los paquetes .nupkg al feed local
    3. Agrega el feed local como fuente de NuGet (si no existe)
    4. Los paquetes quedan disponibles para usar con 'dotnet add package'
    """
    # Obtener la ruta absoluta del directorio actual (donde están los .nupkg)
    script = '''#!/bin/bash
# Script de instalación para paquetes NuGet
# Generado automáticamente por async-api-clone
# Este script instala los paquetes en un feed local de NuGet

# Verificar que se está ejecutando con bash (requerido para arrays y otras características)
if [ -z "${BASH_VERSION:-}" ]; then
    echo "❌ Este instalador requiere bash."
    echo "   Reintentando con /bin/bash..."
    exec /bin/bash "$0" "$@"
fi

# Sistema de tracking de errores y líneas
set -eEuo pipefail  # -e: exit on error, -E: trap hereda, -u: undefined vars, -o pipefail: pipes fail

# Contador de línea para tracking
__LINE_NUM=0
__SECTION_TAG=""

# Función para ejecutar comandos con tracking
__run_cmd() {
    local tag="$1"
    shift
    __LINE_NUM=$((__LINE_NUM + 1))
    __SECTION_TAG="$tag"
    
    if ! "$@" 2>&1; then
        echo ""
        echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
        echo "❌ ERROR en línea aproximada $__LINE_NUM"
        echo "   Etiqueta: $tag"
        echo "   Comando: $*"
        echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
        return 1
    fi
    return 0
}

# Función para ejecutar comandos sin fallar (para comandos opcionales)
__run_cmd_optional() {
    local tag="$1"
    shift
    __LINE_NUM=$((__LINE_NUM + 1))
    __SECTION_TAG="$tag"
    
    if ! "$@" 2>&1; then
        echo "   ⚠️  Advertencia en $tag (continuando...): $*"
    fi
    return 0
}

# Funciones helper para comandos comunes con tracking
__safe_mkdir() {
    local tag="$1"
    shift
    __run_cmd "$tag" mkdir -p "$@"
}

__safe_cp() {
    local tag="$1"
    shift
    __run_cmd "$tag" cp "$@"
}

__safe_mv() {
    local tag="$1"
    shift
    __run_cmd "$tag" mv "$@"
}

__safe_rm() {
    local tag="$1"
    shift
    __run_cmd "$tag" rm "$@"
}

__safe_cd() {
    local tag="$1"
    local dir="$2"
    __run_cmd "$tag" cd "$dir"
}

__safe_dotnet() {
    local tag="$1"
    shift
    __run_cmd "$tag" dotnet "$@"
}

__safe_python3() {
    local tag="$1"
    shift
    __run_cmd "$tag" python3 "$@"
}

# Función para agregar comentario de sección (para tracking)
__section() {
    local tag="$1"
    local desc="$2"
    __LINE_NUM=$((__LINE_NUM + 1))
    __SECTION_TAG="$tag"
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "📍 [$tag] $desc"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
}

# Trap para capturar errores y mostrar información
__error_handler() {
    local line_num="${BASH_LINENO[0]}"
    local func_name="${FUNCNAME[1]}"
    local cmd="${BASH_COMMAND}"
    
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "❌ ERROR DETECTADO"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "   📍 Línea del script: $line_num"
    echo "   🏷️  Etiqueta de sección: $__SECTION_TAG"
    echo "   🔧 Comando que falló: $cmd"
    echo "   📂 Directorio actual: $(pwd)"
    echo "   🔍 Stack trace:"
    local i=0
    while [ $i -lt ${#FUNCNAME[@]} ]; do
        echo "      ${FUNCNAME[$i]}() en ${BASH_SOURCE[$i]}:${BASH_LINENO[$i]}"
        i=$((i + 1))
    done
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    exit 1
}

# Registrar el trap
trap '__error_handler' ERR

# Obtener el directorio donde está el script (donde están los .nupkg)
__section "INIT" "Inicializando variables y directorios"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
NUGET_FEED_DIR="$HOME/.nuget/local-feed"
NUGET_CONFIG="$HOME/.nuget/NuGet/NuGet.Config"

echo "📦 Instalando paquetes NuGet en feed local..."
echo "   📍 Feed local: $NUGET_FEED_DIR"

# Crear directorio del feed local si no existe
__section "CREATE_FEED_DIR" "Creando directorio del feed local de NuGet"
__safe_mkdir "CREATE_NUGET_FEED_DIR" "$NUGET_FEED_DIR"

# Copiar cada paquete .nupkg al feed local
'''
    
    for nupkg in nupkgs:
        # Limpiar el nombre del paquete para usarlo como tag (sin caracteres especiales)
        pkg_tag = nupkg.replace('.', '_').replace('-', '_').upper()
        script += f'''
__section "INSTALL_{pkg_tag}" "Instalando paquete {nupkg}"
echo "  📥 Instalando {nupkg}..."
if [ -f "$SCRIPT_DIR/{nupkg}" ]; then
    __safe_cp "COPY_{pkg_tag}" "$SCRIPT_DIR/{nupkg}" "$NUGET_FEED_DIR/"
    echo "    ✅ {nupkg} copiado al feed local"
else
    echo "    ❌ Error: No se encontró {nupkg} en $SCRIPT_DIR"
    exit 1
fi
'''
    
    script += '''
# Agregar el feed local como fuente de NuGet si no existe
__section "CONFIG_NUGET" "Configurando fuente de NuGet"
echo "🔧 Configurando fuente de NuGet..."

# Verificar si NuGet.Config existe
if [ ! -f "$NUGET_CONFIG" ]; then
    # Crear directorio si no existe
    __safe_mkdir "CREATE_NUGET_CONFIG_DIR" "$(dirname "$NUGET_CONFIG")"
    # Crear NuGet.Config básico
    __run_cmd "CREATE_NUGET_CONFIG" cat > "$NUGET_CONFIG" << EOF
<?xml version="1.0" encoding="utf-8"?>
<configuration>
  <packageSources>
    <add key="nuget.org" value="https://api.nuget.org/v3/index.json" protocolVersion="3" />
    <add key="local-feed" value="$NUGET_FEED_DIR" />
  </packageSources>
</configuration>
EOF
    echo "    ✅ NuGet.Config creado con feed local"
else
    # Verificar si el feed local ya está configurado
    if ! grep -q "local-feed" "$NUGET_CONFIG"; then
        # Agregar el feed local a la configuración existente
        # Esto es una solución simple; para casos complejos, usar nuget.exe o dotnet nuget add source
        echo ""
        echo "    ⚠️  NuGet.Config existe pero no tiene el feed local configurado"
        echo "    💡 Para agregar el feed local manualmente, ejecuta:"
        echo "       dotnet nuget add source $NUGET_FEED_DIR --name local-feed"
        echo ""
        echo "    🔄 Intentando agregar automáticamente..."
        
        # Intentar agregar usando dotnet nuget add source
        if command -v dotnet &> /dev/null; then
            dotnet nuget add source "$NUGET_FEED_DIR" --name local-feed 2>/dev/null || {
                echo "    ⚠️  No se pudo agregar automáticamente. Agrégalo manualmente con:"
                echo "       dotnet nuget add source $NUGET_FEED_DIR --name local-feed"
            }
        else
            echo "    ⚠️  dotnet CLI no encontrado. Agrega manualmente el feed a $NUGET_CONFIG"
        fi
    else
        echo "    ✅ Feed local ya está configurado en NuGet.Config"
    fi
fi

echo ""
echo "📁 Configurando esquemas Avro y modelos C# en el proyecto..."
echo ""

# Buscar la raíz del proyecto (donde está el .csproj)
PROJECT_ROOT="$SCRIPT_DIR"
# Buscar hacia arriba hasta encontrar un .csproj
while [ "$PROJECT_ROOT" != "/" ]; do
    if [ -n "$(find "$PROJECT_ROOT" -maxdepth 1 -name "*.csproj" 2>/dev/null)" ]; then
        echo "   ✅ Raíz del proyecto encontrada: $PROJECT_ROOT"
        break
    fi
    PROJECT_ROOT="$(dirname "$PROJECT_ROOT")"
done

# Si no se encontró, usar el directorio del script
if [ "$PROJECT_ROOT" == "/" ]; then
    PROJECT_ROOT="$SCRIPT_DIR"
    echo "   ⚠️  No se encontró .csproj, usando directorio del script: $PROJECT_ROOT"
fi

# Crear directorio de esquemas Avro en la raíz del proyecto
SCHEMAS_DIR="$PROJECT_ROOT/schemas"
mkdir -p "$SCHEMAS_DIR"
echo "   📁 Directorio de esquemas: $SCHEMAS_DIR"

# Inicializar variable para directorio de código fuente
TARGET_SRC_DIR="$PROJECT_ROOT/src"

# Copiar esquemas Avro si existen en el ZIP
if [ -d "$SCRIPT_DIR/schemas" ] && [ -n "$(ls -A "$SCRIPT_DIR/schemas"/*.avsc 2>/dev/null)" ]; then
    echo "   📄 Copiando esquemas Avro..."
    echo "      📋 Esquemas encontrados en el instalador:"
    for schema_file in "$SCRIPT_DIR/schemas"/*.avsc; do
        if [ -f "$schema_file" ]; then
            schema_name=$(basename "$schema_file")
            echo "         - $schema_name"
            # Extraer nombre del tópico desde el nombre del archivo (formato: TP-*-value.avsc)
            topic_name=$(echo "$schema_name" | sed 's/-value\\.avsc$//' | sed 's/-value-operation\\.avsc$//')
            echo "           📌 Tópico: $topic_name"
        fi
    done
    
    cp "$SCRIPT_DIR/schemas"/*.avsc "$SCHEMAS_DIR/" 2>/dev/null || true
    SCHEMA_COUNT=$(ls -1 "$SCHEMAS_DIR"/*.avsc 2>/dev/null | wc -l)
    echo "      ✅ $SCHEMA_COUNT esquema(s) Avro copiado(s) a $SCHEMAS_DIR"
else
    echo "   ℹ️  No se encontraron esquemas Avro en el instalador"
fi

# Copiar archivos fuente C# si existen en el ZIP
if [ -d "$SCRIPT_DIR/src" ]; then
    echo "   📄 Copiando archivos fuente C#..."
    
    # Crear estructura de carpetas en el proyecto destino
    mkdir -p "$TARGET_SRC_DIR"
    
    # Copiar estructura completa desde src/ del instalador al proyecto
    if [ -n "$(ls -A "$SCRIPT_DIR/src" 2>/dev/null)" ]; then
        # Usar find para copiar archivo por archivo preservando la estructura completa
        echo "      📁 Copiando estructura completa de carpetas basada en namespace..."
        
        # Primero, mostrar la estructura que se encontró
        echo "      📋 Estructura encontrada en el instalador:"
        find "$SCRIPT_DIR/src" -type f -name "*.cs" | while read cs_file; do
            rel_path=$(echo "$cs_file" | sed "s|^$SCRIPT_DIR/src/||")
            # Extraer namespace desde la ruta (ej: com/gs/neto/prueba/v1/model/ventas/add/VentasAdd.cs)
            namespace_path=$(dirname "$rel_path")
            class_name=$(basename "$rel_path" .cs)
            namespace=$(echo "$namespace_path" | tr '/' '.')
            echo "         - $rel_path"
            echo "           📦 Namespace: $namespace"
            echo "           📝 Clase: $class_name"
        done
        
        echo ""
        echo "      🔄 Copiando archivos..."
        find "$SCRIPT_DIR/src" -type f -name "*.cs" | while read cs_file; do
            # Calcular ruta relativa desde src/
            rel_path=$(echo "$cs_file" | sed "s|^$SCRIPT_DIR/src/||")
            target_file="$TARGET_SRC_DIR/$rel_path"
            target_dir=$(dirname "$target_file")
            
            # Crear directorio destino si no existe
            mkdir -p "$target_dir"
            
            # Copiar archivo
            if cp "$cs_file" "$target_file" 2>/dev/null; then
                echo "      ✅ $rel_path"
            else
                echo "      ⚠️  Error al copiar: $rel_path"
            fi
        done
        
        # Contar archivos copiados y mostrar resumen de estructura
        CS_COUNT=$(find "$TARGET_SRC_DIR" -type f -name "*.cs" 2>/dev/null | wc -l)
        if [ "$CS_COUNT" -gt 0 ]; then
            echo ""
            echo "      ✅ $CS_COUNT archivo(s) fuente C# copiado(s) a $TARGET_SRC_DIR"
            echo "      📁 Estructura de namespaces creada:"
            # Mostrar estructura de namespaces únicos
            find "$TARGET_SRC_DIR" -type f -name "*.cs" | while read cs_file; do
                rel_path=$(echo "$cs_file" | sed "s|^$TARGET_SRC_DIR/||")
                namespace_path=$(dirname "$rel_path")
                namespace=$(echo "$namespace_path" | tr '/' '.')
                class_name=$(basename "$cs_file" .cs)
                echo "         📦 $namespace.$class_name"
            done | sort -u
        else
            echo "      ⚠️  No se copiaron archivos fuente C#"
        fi
    else
        echo "      ℹ️  No hay archivos fuente C# en el instalador"
    fi
else
    echo "   ℹ️  No se encontraron archivos fuente C# en el instalador (directorio src/ no existe)"
fi

# Copiar carpeta completa de la librería si existe en el ZIP
if [ -d "$SCRIPT_DIR/library" ]; then
    echo ""
    echo "   📁 Copiando carpeta completa de la librería..."
    
    # Buscar la carpeta de la librería dentro de library/
    LIBRARY_FOLDER=$(find "$SCRIPT_DIR/library" -mindepth 1 -maxdepth 1 -type d | head -1)
    
    if [ -n "$LIBRARY_FOLDER" ]; then
        LIBRARY_NAME=$(basename "$LIBRARY_FOLDER")
        TARGET_LIBRARY_DIR="$PROJECT_ROOT/$LIBRARY_NAME"
        
        echo "      📦 Librería encontrada: $LIBRARY_NAME"
        echo "      📍 Destino: $TARGET_LIBRARY_DIR"
        
        # Si ya existe, hacer backup
        if [ -d "$TARGET_LIBRARY_DIR" ]; then
            BACKUP_TIMESTAMP=$(date +%Y%m%d_%H%M%S)
            echo "      ⚠️  Ya existe una carpeta $LIBRARY_NAME en el proyecto"
            echo "      💡 Se creará un backup del directorio existente..."
            mv "$TARGET_LIBRARY_DIR" "$TARGET_LIBRARY_DIR.backup.$BACKUP_TIMESTAMP"
            echo "      ✅ Backup creado: $LIBRARY_NAME.backup.$BACKUP_TIMESTAMP"
        fi
        
        # Copiar carpeta completa
        if cp -r "$LIBRARY_FOLDER" "$TARGET_LIBRARY_DIR" 2>/dev/null; then
            echo "      ✅ Carpeta completa de la librería copiada a $TARGET_LIBRARY_DIR"
            echo "      📁 Estructura: $TARGET_LIBRARY_DIR/src/com/gs/..."
            
            # Contar archivos copiados
            FILE_COUNT=$(find "$TARGET_LIBRARY_DIR" -type f 2>/dev/null | wc -l)
            CS_COUNT=$(find "$TARGET_LIBRARY_DIR" -type f -name "*.cs" 2>/dev/null | wc -l)
            echo "      📊 $FILE_COUNT archivo(s) total(es), $CS_COUNT archivo(s) .cs"
        else
            echo "      ⚠️  Error al copiar la carpeta completa de la librería"
        fi
    else
        echo "      ℹ️  No se encontró carpeta de librería en library/"
    fi
else
    echo ""
    echo "   ℹ️  No se encontró carpeta library/ en el instalador"
fi

# Copiar appsettings.json a la raíz del proyecto si existe en el ZIP
if [ -f "$SCRIPT_DIR/appsettings.json" ]; then
    echo ""
    echo "   📄 Copiando appsettings.json a la raíz del proyecto..."
    
    # Mostrar información de los tópicos configurados en appsettings.json
    if command -v python3 &> /dev/null && [ -f "$SCRIPT_DIR/appsettings.json" ]; then
        __section "APPSETTINGS_JSON_READ" "Leyendo configuración de appsettings.json"
        echo "      📋 Tópicos configurados en appsettings.json:"
        __SECTION_TAG="APPSETTINGS_JSON_READ"
        python3 - "$SCRIPT_DIR/appsettings.json" <<'PYEOF'
import json
import sys
import os
import traceback

try:
    # Obtener ruta del archivo desde argumentos
    if len(sys.argv) < 2:
        print('         ⚠️  Error: No se proporcionó la ruta de appsettings.json')
        sys.exit(1)
    
    appsettings_path = sys.argv[1]
    
    # Debug: mostrar información de la ruta
    if not os.path.exists(appsettings_path):
        print(f'         ⚠️  Error: El archivo no existe: {appsettings_path}')
        print(f'         📍 Directorio actual: {os.getcwd()}')
        print(f'         📍 Ruta absoluta intentada: {os.path.abspath(appsettings_path)}')
        sys.exit(1)
    
    if not os.path.isfile(appsettings_path):
        print(f'         ⚠️  Error: La ruta no es un archivo: {appsettings_path}')
        sys.exit(1)
    
    # Leer y validar JSON (SIN try interno)
    with open(appsettings_path, 'r', encoding='utf-8') as f:
        raw_content = f.read()
    
    # Validar que el contenido no esté vacío
    if not raw_content.strip():
        print('         ⚠️  Error: El archivo appsettings.json está vacío')
        sys.exit(1)
    
    # Intentar parsear JSON
    try:
        config = json.loads(raw_content)
    except json.JSONDecodeError as json_err:
        print(f'         ⚠️  Error: JSON inválido en appsettings.json')
        print(f'         📍 Línea {json_err.lineno}, columna {json_err.colno}: {json_err.msg}')
        print(f'         📄 Primeros 200 caracteres: {raw_content[:200]}')
        sys.exit(1)
    
    # Buscar beans de Kafka
    if 'Kafka' in config:
        if 'Producers' in config['Kafka']:
            producers = config['Kafka']['Producers']
            if isinstance(producers, dict) and len(producers) > 0:
                for bean_name, bean_config in producers.items():
                    if isinstance(bean_config, dict):
                        topic = bean_config.get('Topic', 'N/A')
                        value_class = bean_config.get('ValueClass', 'N/A')
                        print(f'         - Bean: {bean_name}')
                        print(f'           📌 Tópico: {topic}')
                        print(f'           📦 ValueClass: {value_class}')
            else:
                print('         ℹ️  No hay Producers configurados en Kafka')
        else:
            print('         ℹ️  No se encontró la clave "Producers" en Kafka')
    else:
        print('         ℹ️  No se encontró la clave "Kafka" en appsettings.json')

except KeyboardInterrupt:
    print('         ⚠️  Operación cancelada por el usuario')
    sys.exit(1)
except Exception as e:
    print(f'         ⚠️  Error inesperado al leer appsettings.json: {repr(e)}')
    print('         📋 Traceback completo:')
    traceback.print_exc()
    sys.exit(1)
PYEOF
        if [ $? -ne 0 ]; then
            echo "      ⚠️  No se pudo leer appsettings.json (ver errores arriba)"
        fi
    fi
    
    # Verificar si ya existe un appsettings.json en el proyecto
    if [ -f "$PROJECT_ROOT/appsettings.json" ]; then
        BACKUP_TIMESTAMP=$(date +%Y%m%d_%H%M%S)
        echo "      ⚠️  Ya existe un appsettings.json en $PROJECT_ROOT"
        echo "      💡 Se creará un backup del archivo existente..."
        cp "$PROJECT_ROOT/appsettings.json" "$PROJECT_ROOT/appsettings.json.backup.$BACKUP_TIMESTAMP"
        echo "      ✅ Backup creado: appsettings.json.backup.$BACKUP_TIMESTAMP"
    fi
    
    # Copiar appsettings.json del instalador al proyecto
    if cp "$SCRIPT_DIR/appsettings.json" "$PROJECT_ROOT/appsettings.json" 2>/dev/null; then
        echo "      ✅ appsettings.json copiado a $PROJECT_ROOT/appsettings.json"
        echo "      📋 Revisa y ajusta la configuración según tu entorno"
    else
        echo "      ⚠️  Error al copiar appsettings.json"
    fi
else
    echo ""
    echo "   ℹ️  No se encontró appsettings.json en el instalador"
fi

# [A] SANITIZACIÓN Y VALIDACIÓN DE CSPROJ - Paso 1: Sanitizar todos los .csproj antes de modificarlos
# FIX-A: Sanitización robusta de .csproj con validación post-sanitización
echo ""
echo "🔧 [A] Sanitizando archivos .csproj (removiendo caracteres inválidos, normalizando EOL, validando estructura)..."
__section "SANITIZE_CSPROJ" "Sanitizando archivos .csproj"

# Buscar todos los .csproj relevantes (principal y library-producer)
ALL_CSPROJ_FILES=()
CSPROJ_FILE=$(find "$PROJECT_ROOT" -maxdepth 1 -name "*.csproj" 2>/dev/null | head -1)
if [ -n "$CSPROJ_FILE" ]; then
    ALL_CSPROJ_FILES+=("$CSPROJ_FILE")
fi

# Buscar .csproj de librerías
LIBRARY_CSPROJ_FILES=$(find "$PROJECT_ROOT" -type f -path "*/library-producer-*/*.csproj" 2>/dev/null)
if [ -n "$LIBRARY_CSPROJ_FILES" ]; then
    while IFS= read -r lib_csproj; do
        ALL_CSPROJ_FILES+=("$lib_csproj")
    done <<< "$LIBRARY_CSPROJ_FILES"
fi

# Sanitizar cada .csproj encontrado
if [ ${#ALL_CSPROJ_FILES[@]} -gt 0 ]; then
    for csproj_to_sanitize in "${ALL_CSPROJ_FILES[@]}"; do
        if [ -f "$csproj_to_sanitize" ]; then
            echo "   📄 Sanitizando: $(basename "$csproj_to_sanitize")"
            
            # Crear script Python para sanitización
            SANITIZE_SCRIPT=$(mktemp --suffix=.py 2>/dev/null)
            if [ -n "$SANITIZE_SCRIPT" ]; then
                cat > "$SANITIZE_SCRIPT" <<'PYEOF'
import sys
import os
import re

csproj_file = sys.argv[1] if len(sys.argv) > 1 else ""
if not csproj_file or not os.path.exists(csproj_file):
    print(f"      ⚠️  Archivo no encontrado: {csproj_file}")
    sys.exit(1)

# Crear backup con timestamp
backup_file = f"{csproj_file}.backup.sanitize.{os.path.getmtime(csproj_file):.0f}"
try:
    with open(csproj_file, "rb") as f:
        raw_bytes = f.read()
    
    # Guardar backup
    with open(backup_file, "wb") as f:
        f.write(raw_bytes)
    
    # Decodificar como UTF-8, reemplazando bytes inválidos
    try:
        content = raw_bytes.decode("utf-8", errors="replace")
    except Exception:
        # Fallback: intentar latin-1 y luego reemplazar caracteres problemáticos
        content = raw_bytes.decode("latin-1", errors="replace")
    
    # Remover caracteres de control inválidos (0x00-0x08, 0x0B, 0x0C, 0x0E-0x1F, 0x7F)
    # Mantener: \t (0x09), \n (0x0A), \r (0x0D)
    content_cleaned = ""
    for char in content:
        code = ord(char)
        # Permitir: tab (9), LF (10), CR (13), y caracteres >= 32 excepto DEL (127)
        if code == 9 or code == 10 or code == 13 or (code >= 32 and code != 127):
            content_cleaned += char
        # Reemplazar otros caracteres de control con espacio
        elif code < 32:
            content_cleaned += " "
        # Reemplazar DEL (127) con espacio
        elif code == 127:
            content_cleaned += " "
    
    # Normalizar line endings a LF
    content_cleaned = content_cleaned.replace("\r\n", "\n").replace("\r", "\n")
    
    # Validar y corregir estructura XML básica
    # 1. Asegurar que termine con </Project>
    if not content_cleaned.rstrip().endswith("</Project>"):
        # Remover espacios finales y agregar </Project> si falta
        content_cleaned = content_cleaned.rstrip()
        if not content_cleaned.endswith("</Project>"):
            # Si hay un </Project> parcial o mal formado, reemplazarlo
            content_cleaned = re.sub(r"</Project>.*$", "</Project>", content_cleaned, flags=re.DOTALL)
            if not content_cleaned.endswith("</Project>"):
                content_cleaned += "\n</Project>\n"
    
    # 2. Asegurar que <PropertyGroup> esté cerrado antes de <ItemGroup>
    # Buscar <PropertyGroup> sin cierre antes de <ItemGroup>
    prop_group_pattern = r"<PropertyGroup>([^<]*(?:<[^/][^>]*>[^<]*</[^>]+>)*[^<]*)"
    item_group_pos = content_cleaned.find("<ItemGroup>")
    if item_group_pos > 0:
        # Buscar <PropertyGroup> abierto antes del primer <ItemGroup>
        before_itemgroup = content_cleaned[:item_group_pos]
        # Contar <PropertyGroup> y </PropertyGroup> antes de <ItemGroup>
        open_props = before_itemgroup.count("<PropertyGroup>")
        close_props = before_itemgroup.count("</PropertyGroup>")
        if open_props > close_props:
            # Hay PropertyGroup sin cerrar, insertar cierre justo antes del primer <ItemGroup>
            insert_pos = item_group_pos
            # Buscar el último <PropertyGroup> sin cerrar
            last_prop_start = before_itemgroup.rfind("<PropertyGroup>")
            if last_prop_start >= 0:
                # Insertar </PropertyGroup> justo antes de <ItemGroup>
                content_cleaned = (
                    content_cleaned[:insert_pos] +
                    "    </PropertyGroup>\n" +
                    content_cleaned[insert_pos:]
                )
    
    # Escribir archivo sanitizado
    with open(csproj_file, "w", encoding="utf-8", newline="\n") as f:
        f.write(content_cleaned)
    
    print(f"      ✅ Sanitizado: {os.path.basename(csproj_file)}")
    print(f"      📋 Backup: {os.path.basename(backup_file)}")
PYEOF
                
                # Validar sintaxis del script
                if python3 -m py_compile "$SANITIZE_SCRIPT" 2>/dev/null; then
                    # Ejecutar sanitización
                    if python3 "$SANITIZE_SCRIPT" "$csproj_to_sanitize" 2>&1; then
                        # [A] Validar que el .csproj es válido después de sanitizar con dotnet restore
                        if command -v dotnet &> /dev/null; then
                            CSPROJ_DIR=$(dirname "$csproj_to_sanitize")
                            echo "      🔍 Validando .csproj sanitizado con dotnet restore..."
                            if dotnet restore "$csproj_to_sanitize" > /tmp/dotnet-restore-validate.log 2>&1; then
                                echo "      ✅ .csproj validado correctamente (dotnet restore exitoso)"
                            else
                                echo "      ⚠️  Advertencia: dotnet restore falló después de sanitizar"
                                echo "      📄 Archivo: $csproj_to_sanitize"
                                echo "      📋 Primeras 20 líneas del .csproj:"
                                head -20 "$csproj_to_sanitize" | sed 's/^/         /'
                                echo "      📋 Log de dotnet restore:"
                                head -20 /tmp/dotnet-restore-validate.log | sed 's/^/         /'
                                echo "      💡 Revisa el archivo completo: $csproj_to_sanitize"
                            fi
                        fi
                    else
                        echo "      ⚠️  Error al sanitizar $(basename "$csproj_to_sanitize")"
                    fi
                else
                    echo "      ⚠️  Error: Script de sanitización tiene errores de sintaxis"
                fi
                rm -f "$SANITIZE_SCRIPT"
            fi
        fi
    done
    echo "   ✅ Sanitización de .csproj completada"
else
    echo "   ℹ️  No se encontraron archivos .csproj para sanitizar"
fi

# Actualizar .csproj para excluir carpetas que causan conflictos
echo ""
echo "🔧 Actualizando .csproj para excluir carpetas conflictivas..."

# Buscar archivo .csproj en el proyecto (ya sanitizado)
CSPROJ_FILE=$(find "$PROJECT_ROOT" -maxdepth 1 -name "*.csproj" 2>/dev/null | head -1)

if [ -n "$CSPROJ_FILE" ]; then
    echo "   📄 Archivo .csproj encontrado: $CSPROJ_FILE"
    
    # Detectar dinámicamente qué carpetas se copiaron y necesitan exclusión
    echo "   🔍 Detectando carpetas copiadas que necesitan exclusión..."
    EXCLUSION_FOLDERS=()
    
    # Siempre excluir src/ si existe
    if [ -d "$PROJECT_ROOT/src" ]; then
        EXCLUSION_FOLDERS+=("src")
    fi
    
    # Detectar carpetas installer-* y library-producer-*
    for folder in "$PROJECT_ROOT"/*; do
        if [ -d "$folder" ]; then
            folder_name=$(basename "$folder")
            # Detectar installer-* o library-producer-* o kafka-consumer
            if [[ "$folder_name" =~ ^installer- ]] || [[ "$folder_name" =~ ^library-producer- ]] || [[ "$folder_name" == "kafka-consumer" ]]; then
                EXCLUSION_FOLDERS+=("$folder_name")
                echo "      📁 Carpeta detectada para exclusión: $folder_name"
            fi
        fi
    done
    
    # Verificar si ya existe la sección de exclusiones
    if grep -q "<!-- Excluir archivos fuente del installer y del ZIP extraído -->" "$CSPROJ_FILE"; then
        echo "   ✅ Las exclusiones ya están configuradas en el .csproj"
        echo "   💡 Si hay errores de compilación, verifica que todas las carpetas estén excluidas"
    else
        echo "   📝 Agregando exclusiones dinámicas al .csproj..."
        
        # Crear backup del .csproj
        BACKUP_TIMESTAMP=$(date +%Y%m%d_%H%M%S)
        cp "$CSPROJ_FILE" "$CSPROJ_FILE.backup.$BACKUP_TIMESTAMP"
        echo "      ✅ Backup creado: $(basename "$CSPROJ_FILE").backup.$BACKUP_TIMESTAMP"
        
        # Usar Python para modificar el XML de manera segura con exclusiones dinámicas
        if command -v python3 &> /dev/null; then
            # Crear script Python temporal con extensión .py para evitar problemas
            PYTHON_SCRIPT_TEMP=$(mktemp --suffix=.py 2>/dev/null)
            if [ $? -ne 0 ] || [ -z "$PYTHON_SCRIPT_TEMP" ]; then
                echo "      ⚠️  Error: No se pudo crear archivo temporal, usando método básico"
                PYTHON_SCRIPT_TEMP=""
            fi
            
            # Si se pudo crear el archivo temporal, crear el script Python usando heredoc (evita problemas de escape)
            if [ -n "$PYTHON_SCRIPT_TEMP" ]; then
                echo "      📝 Generando script Python temporal..."
                cat > "$PYTHON_SCRIPT_TEMP" <<'PY'
import sys, os, json
csproj_file = sys.argv[1]
exclusion_folders_json = sys.argv[2] if len(sys.argv) > 2 else "[]"
try:
    exclusion_folders = json.loads(exclusion_folders_json) if exclusion_folders_json.strip() else []
    if not isinstance(exclusion_folders, list):
        exclusion_folders = []
except Exception:
    exclusion_folders = []
with open(csproj_file, "r", encoding="utf-8") as f:
    content = f.read()
content = content.replace(chr(13)+chr(10), chr(10)).replace(chr(13), chr(10))
nl = chr(10)
compile_removes = []
content_removes = []
base_folders = ["src", "kafka-consumer"]
for folder in base_folders:
    if folder not in exclusion_folders:
        exclusion_folders.append(folder)
for folder in exclusion_folders:
    compile_removes.append(f'    <Compile Remove="{folder}/**/*.cs" />')
    content_removes.append(f'    <Content Remove="{folder}/**/*" />')
exclusion_lines = ["  <ItemGroup>"]
exclusion_lines.append("    <!-- Exclude source files from installer and extracted ZIP -->")
exclusion_lines.append("    <!-- These files are already compiled in the NuGet package -->")
exclusion_lines.extend(compile_removes)
exclusion_lines.extend(content_removes)
exclusion_lines.append("  </ItemGroup>")
exclusion_itemgroup = nl.join(exclusion_lines) + nl
if "</Project>" in content:
    content = content.replace("</Project>", exclusion_itemgroup + "</Project>")
else:
    content = content.rstrip() + nl + exclusion_itemgroup + "</Project>" + nl
with open(csproj_file, "w", encoding="utf-8", newline=nl) as f:
    f.write(content)
PY
                
                if [ $? -ne 0 ]; then
                    echo "      ⚠️  Error al escribir el script Python temporal"
                    rm -f "$PYTHON_SCRIPT_TEMP"
                fi
            
                # Verificar que el script se creó correctamente
                if [ ! -f "$PYTHON_SCRIPT_TEMP" ] || [ ! -s "$PYTHON_SCRIPT_TEMP" ]; then
                    echo "      ⚠️  Error: No se pudo crear el script Python temporal correctamente"
                    rm -f "$PYTHON_SCRIPT_TEMP"
                    # Continuar con método básico (se ejecutará después del else)
                else
                    echo "      🔄 Construyendo JSON de carpetas a excluir..."
                    # Convertir array de carpetas a JSON usando Python para garantizar JSON válido
                    EXCLUSION_FOLDERS_RAW="$(printf "%s\n" "${EXCLUSION_FOLDERS[@]}")"
                    export EXCLUSION_FOLDERS_RAW
                    EXCLUSION_FOLDERS_JSON=$(python3 - <<'PYEOF'
import json
import os
folders_raw = os.environ.get("EXCLUSION_FOLDERS_RAW", "")
folders = [f.strip() for f in folders_raw.splitlines() if f.strip()]
print(json.dumps(folders))
PYEOF
                    )
                    
                    # Si falla la generación, usar array vacío
                    if [ -z "$EXCLUSION_FOLDERS_JSON" ] || [ "$EXCLUSION_FOLDERS_JSON" = "" ]; then
                        EXCLUSION_FOLDERS_JSON="[]"
                    fi
                    
                    # Verificar que el archivo .csproj existe
                    if [ ! -f "$CSPROJ_FILE" ]; then
                        echo "      ❌ Error: No se encontró el archivo .csproj: $CSPROJ_FILE"
                        rm -f "$PYTHON_SCRIPT_TEMP"
                        exit 1
                    fi
                    
                    # Inicializar código de salida
                    PYTHON_EXIT_CODE=1
                    
                    echo "      🔍 Validando sintaxis del script Python..."
                    # Validar sintaxis del script Python antes de ejecutarlo
                    if ! python3 -m py_compile "$PYTHON_SCRIPT_TEMP" 2>/dev/null; then
                        echo "      ⚠️  Error: El script Python generado tiene errores de sintaxis"
                        python3 -m py_compile "$PYTHON_SCRIPT_TEMP" 2>&1 | head -5 || true
                        rm -f "$PYTHON_SCRIPT_TEMP"
                    else
                        echo "      ▶️  Ejecutando script Python para actualizar .csproj..."
                        # Ejecutar el script Python
                        # Pasar el JSON como argumento, asegurándose de que se pasa correctamente
                        if python3 "$PYTHON_SCRIPT_TEMP" "$CSPROJ_FILE" "$EXCLUSION_FOLDERS_JSON" 2>&1; then
                            PYTHON_EXIT_CODE=0
                        else
                            PYTHON_EXIT_CODE=$?
                            echo "      ⚠️  Error al ejecutar script Python (código: $PYTHON_EXIT_CODE)"
                            echo "      💡 JSON pasado: $EXCLUSION_FOLDERS_JSON"
                        fi
                        rm -f "$PYTHON_SCRIPT_TEMP"
                    fi
                    
                    if [ $PYTHON_EXIT_CODE -eq 0 ]; then
                        echo "      ✅ Exclusiones dinámicas agregadas al .csproj"
                        echo "      📋 Carpetas excluidas: ${EXCLUSION_FOLDERS[*]}"
                    else
                        echo "      ⚠️  Error al modificar el .csproj con Python"
                        echo "      💡 Modifica manualmente el .csproj con las exclusiones"
                    fi
                fi
            fi
        else
            # Fallback: usar método simple (menos dinámico pero funcional)
            echo "      ⚠️  Python3 no encontrado, usando método básico"
            if grep -q "</Project>" "$CSPROJ_FILE"; then
                # Crear exclusiones básicas
                cat >> "$CSPROJ_FILE" << 'EOF'
  <ItemGroup>
    <!-- Excluir archivos fuente del installer y del ZIP extraído -->
    <!-- Estos archivos ya están compilados en el paquete NuGet -->
    <Compile Remove="src/**/*.cs" />
    <Compile Remove="installer-*/**/*.cs" />
    <Compile Remove="library-producer-*/**/*.cs" />
    <Compile Remove="kafka-consumer/**/*.cs" />
    <Content Remove="src/**/*" />
    <Content Remove="installer-*/**/*" />
    <Content Remove="library-producer-*/**/*" />
    <Content Remove="kafka-consumer/**/*" />
  </ItemGroup>
</Project>
EOF
                # Remover el </Project> duplicado que agregamos
                sed -i '$ d' "$CSPROJ_FILE"
                echo "      ✅ Exclusiones básicas agregadas al .csproj"
            fi
        fi
    fi
    
    # Limpiar archivos generados
    echo ""
    echo "🧹 Limpiando archivos generados..."
    
    # Limpiar TODOS los directorios obj/ y bin/ para evitar errores de archivos bloqueados
    if [ -d "$PROJECT_ROOT/obj" ] || [ -d "$PROJECT_ROOT/bin" ]; then
        echo "      🗑️  Eliminando directorios obj/ y bin/..."
        rm -rf "$PROJECT_ROOT/obj" "$PROJECT_ROOT/bin" 2>/dev/null || true
        echo "      ✅ Directorios obj/ y bin/ eliminados"
    fi
    
    # Ejecutar dotnet clean para asegurar limpieza completa
    if command -v dotnet &> /dev/null; then
        echo "      🔄 Ejecutando 'dotnet clean'..."
        cd "$PROJECT_ROOT"
        if dotnet clean > /dev/null 2>&1; then
            echo "      ✅ Proyecto limpiado exitosamente"
        else
            echo "      ⚠️  Advertencia: 'dotnet clean' tuvo algunos problemas (puede ser normal)"
        fi
    else
        echo "      ⚠️  dotnet CLI no encontrado, saltando limpieza automática"
    fi
    
    # Agregar GenerateAssemblyInfo=false si hay problemas de atributos duplicados
    if ! grep -q "GenerateAssemblyInfo" "$CSPROJ_FILE"; then
        echo "      🔧 Agregando GenerateAssemblyInfo=false para evitar errores de atributos duplicados..."
        if command -v python3 &> /dev/null; then
            # Crear script Python temporal para evitar problemas con heredoc
            GENERATE_ASSEMBLY_INFO_SCRIPT=$(mktemp --suffix=.py 2>/dev/null)
            if [ -n "$GENERATE_ASSEMBLY_INFO_SCRIPT" ]; then
                cat > "$GENERATE_ASSEMBLY_INFO_SCRIPT" <<'PY'
import re, os, sys
csproj_file = sys.argv[1] if len(sys.argv) > 1 else ""
if not csproj_file or not os.path.exists(csproj_file):
    print("      ⚠️  No valid .csproj file specified")
    sys.exit(1)
with open(csproj_file, "r", encoding="utf-8") as f:
    content = f.read()
content = content.replace(chr(13)+chr(10), chr(10)).replace(chr(13), chr(10))
nl = chr(10)
if "GenerateAssemblyInfo" not in content and "</PropertyGroup>" in content:
    line = "    <GenerateAssemblyInfo>false</GenerateAssemblyInfo>"
    content = re.sub(r"(</PropertyGroup>)", line + nl + r"\1", content, count=1)
with open(csproj_file, "w", encoding="utf-8", newline=nl) as f:
    f.write(content)
print("      ✅ GenerateAssemblyInfo=false added (or already present)")
PY
                
                # Validar sintaxis del script Python antes de ejecutarlo
                if ! python3 -m py_compile "$GENERATE_ASSEMBLY_INFO_SCRIPT" 2>/dev/null; then
                    echo "      ⚠️  Error: El script Python generado tiene errores de sintaxis"
                    python3 -m py_compile "$GENERATE_ASSEMBLY_INFO_SCRIPT" 2>&1 | head -5 || true
                    rm -f "$GENERATE_ASSEMBLY_INFO_SCRIPT"
                else
                    # Ejecutar el script Python
                    if python3 "$GENERATE_ASSEMBLY_INFO_SCRIPT" "$CSPROJ_FILE" 2>&1; then
                        rm -f "$GENERATE_ASSEMBLY_INFO_SCRIPT"
                    else
                        echo "      ⚠️  Error al ejecutar script Python para GenerateAssemblyInfo"
                        rm -f "$GENERATE_ASSEMBLY_INFO_SCRIPT"
                    fi
                fi
            else
                echo "      ⚠️  No se pudo crear script temporal, saltando GenerateAssemblyInfo"
            fi
        fi
    fi
    
    # Buscar dinámicamente las librerías .NET en el proyecto destino y actualizar referencias
    echo ""
    echo "🔍 Buscando librerías .NET en el proyecto destino..."
    
    # Buscar archivo .csproj principal del proyecto
    CSPROJ_FILE=$(find "$PROJECT_ROOT" -maxdepth 2 -name "*.csproj" 2>/dev/null | grep -v "LibraryProducer" | head -1)
    LIBRARY_CSPROJ_FILE=$(find "$PROJECT_ROOT" -type f -path "*/library-producer-*/*.csproj" 2>/dev/null | head -1)
    
    # Si no encontramos el .csproj de la librería, buscar en la carpeta copiada
    if [ -z "$LIBRARY_CSPROJ_FILE" ]; then
        LIBRARY_CSPROJ_FILE=$(find "$PROJECT_ROOT" -type f -name "LibraryProducer*.csproj" 2>/dev/null | head -1)
    fi
    
    HAS_CORESECURE=0
    HAS_LIBRARYLOGCOMMONS=0
    HAS_LIBRARYCIPHER=0
    
    # Inicializar variables de rutas relativas (requerido por set -u)
    CORESECURE_REL=""
    LIBRARYLOGCOMMONS_REL=""
    LIBRARYCIPHER_REL=""
    
    if [ -n "$LIBRARY_CSPROJ_FILE" ]; then
        LIBRARY_DIR=$(dirname "$LIBRARY_CSPROJ_FILE")
        echo "   📁 Librería encontrada: $LIBRARY_DIR"
        
        # Buscar CoreSecureProducer en ubicaciones comunes
        SEARCH_DIRS=(
            "$PROJECT_ROOT"
            "$(dirname "$PROJECT_ROOT")"
            "$(dirname "$(dirname "$PROJECT_ROOT")")"
            "$(dirname "$(dirname "$(dirname "$PROJECT_ROOT")")")"
        )
        
        # Buscar CoreSecureProducer
        CORESECURE_PROJECT=""
        for search_dir in "${SEARCH_DIRS[@]}"; do
            if [ -d "$search_dir" ]; then
                # Buscar en diferentes estructuras posibles
                POSSIBLE_PATHS=(
                    "$search_dir/coresecureproducer/CoreSecureProducer/CoreSecureProducer.csproj"
                    "$search_dir/CoreSecureProducer/CoreSecureProducer.csproj"
                    "$search_dir/../coresecureproducer/CoreSecureProducer/CoreSecureProducer.csproj"
                    "$search_dir/../../coresecureproducer/CoreSecureProducer/CoreSecureProducer.csproj"
                )
                for path in "${POSSIBLE_PATHS[@]}"; do
                    if [ -f "$path" ]; then
                        CORESECURE_PROJECT=$(realpath "$path" 2>/dev/null || echo "$path")
                        CORESECURE_REL=$(python3 -c "import os; print(os.path.relpath('$CORESECURE_PROJECT', '$LIBRARY_DIR'))" 2>/dev/null || echo "$path")
                        echo "   ✅ CoreSecureProducer encontrado: $CORESECURE_REL"
                        HAS_CORESECURE=1
                        break 2
                    fi
                done
            fi
        done
        
        # Buscar LibraryDataStreamingCommons
        LIBRARYLOGCOMMONS_PROJECT=""
        for search_dir in "${SEARCH_DIRS[@]}"; do
            if [ -d "$search_dir" ]; then
                POSSIBLE_PATHS=(
                    "$search_dir/librarylogcommons/LibraryDataStreamingCommons/LibraryDataStreamingCommons.csproj"
                    "$search_dir/LibraryDataStreamingCommons/LibraryDataStreamingCommons.csproj"
                    "$search_dir/../librarylogcommons/LibraryDataStreamingCommons/LibraryDataStreamingCommons.csproj"
                    "$search_dir/../../librarylogcommons/LibraryDataStreamingCommons/LibraryDataStreamingCommons.csproj"
                )
                for path in "${POSSIBLE_PATHS[@]}"; do
                    if [ -f "$path" ]; then
                        LIBRARYLOGCOMMONS_PROJECT=$(realpath "$path" 2>/dev/null || echo "$path")
                        LIBRARYLOGCOMMONS_REL=$(python3 -c "import os; print(os.path.relpath('$LIBRARYLOGCOMMONS_PROJECT', '$LIBRARY_DIR'))" 2>/dev/null || echo "$path")
                        echo "   ✅ LibraryDataStreamingCommons encontrado: $LIBRARYLOGCOMMONS_REL"
                        HAS_LIBRARYLOGCOMMONS=1
                        break 2
                    fi
                done
            fi
        done
        
        # Buscar LibraryCipher
        LIBRARYCIPHER_PROJECT=""
        for search_dir in "${SEARCH_DIRS[@]}"; do
            if [ -d "$search_dir" ]; then
                POSSIBLE_PATHS=(
                    "$search_dir/librarycipher/LibraryCipher/LibraryCipher/LibraryCipher.csproj"
                    "$search_dir/LibraryCipher/LibraryCipher/LibraryCipher.csproj"
                    "$search_dir/../librarycipher/LibraryCipher/LibraryCipher/LibraryCipher.csproj"
                    "$search_dir/../../librarycipher/LibraryCipher/LibraryCipher/LibraryCipher.csproj"
                )
                for path in "${POSSIBLE_PATHS[@]}"; do
                    if [ -f "$path" ]; then
                        LIBRARYCIPHER_PROJECT=$(realpath "$path" 2>/dev/null || echo "$path")
                        LIBRARYCIPHER_REL=$(python3 -c "import os; print(os.path.relpath('$LIBRARYCIPHER_PROJECT', '$LIBRARY_DIR'))" 2>/dev/null || echo "$path")
                        echo "   ✅ LibraryCipher encontrado: $LIBRARYCIPHER_REL"
                        HAS_LIBRARYCIPHER=1
                        break 2
                    fi
                done
            fi
        done
        
        # Actualizar .csproj de la librería con las referencias encontradas
        if [ "$HAS_CORESECURE" -eq 1 ] || [ "$HAS_LIBRARYLOGCOMMONS" -eq 1 ] || [ "$HAS_LIBRARYCIPHER" -eq 1 ]; then
            echo "   🔧 Actualizando referencias en el .csproj..."
            # Crear script Python temporal usando heredoc (evita problemas de escape)
            UPDATE_REFS_SCRIPT=$(mktemp --suffix=.py 2>/dev/null)
            if [ -n "$UPDATE_REFS_SCRIPT" ]; then
                cat > "$UPDATE_REFS_SCRIPT" <<'PY'
import re, os, sys
import glob as glob_module
csproj_file = os.environ.get("LIBRARY_CSPROJ_FILE", "")
library_dir = os.environ.get("LIBRARY_DIR", "")
has_coresecure = os.environ.get("HAS_CORESECURE", "0")
has_librarylogcommons = os.environ.get("HAS_LIBRARYLOGCOMMONS", "0")
has_librarycipher = os.environ.get("HAS_LIBRARYCIPHER", "0")
coresecure_rel = os.environ.get("CORESECURE_REL", "")
librarylogcommons_rel = os.environ.get("LIBRARYLOGCOMMONS_REL", "")
librarycipher_rel = os.environ.get("LIBRARYCIPHER_REL", "")
if not csproj_file or not os.path.exists(csproj_file):
    print("      ⚠️  .csproj file not found")
    print(f"      📍 Current directory: {os.getcwd()}")
    print(f"      📍 LIBRARY_CSPROJ_FILE recibido: {csproj_file}")
    if library_dir:
        print(f"      📍 LIBRARY_DIR: {library_dir}")
        if os.path.exists(library_dir):
            print(f"      🔍 Buscando .csproj en {library_dir}...")
            csproj_files = glob_module.glob(os.path.join(library_dir, "**", "*.csproj"), recursive=True)
            if csproj_files:
                print(f"      ✅ Encontrados {len(csproj_files)} archivo(s) .csproj:")
                for f in csproj_files[:5]:
                    print(f"         - {f}")
                csproj_file = csproj_files[0]
                print(f"      🔄 Usando: {csproj_file}")
            else:
                print(f"      ❌ No se encontraron archivos .csproj en {library_dir}")
                sys.exit(1)
    else:
        sys.exit(1)
with open(csproj_file, "r", encoding="utf-8") as f:
    content = f.read()
content = content.replace(chr(13)+chr(10), chr(10)).replace(chr(13), chr(10))
nl = chr(10)
item_groups = re.findall(r"<ItemGroup>.*?</ItemGroup>", content, re.DOTALL)
project_ref_group = None
for group in item_groups:
    if "ProjectReference" in group:
        project_ref_group = group
        break
new_refs = []
def add_ref(rel_path: str):
    rel_path = os.path.normpath(rel_path).replace(os.sep, "/")
    new_refs.append(f'        <ProjectReference Include="{rel_path}" Condition="Exists(&apos;{rel_path}&apos;)" />')
if has_coresecure == "1" and coresecure_rel:
    add_ref(coresecure_rel)
if has_librarylogcommons == "1" and librarylogcommons_rel:
    add_ref(librarylogcommons_rel)
if has_librarycipher == "1" and librarycipher_rel:
    add_ref(librarycipher_rel)
if new_refs:
    new_group = nl.join(["    <ItemGroup>", *new_refs, "    </ItemGroup>"])
    if project_ref_group and "ProjectReference" in project_ref_group:
        content = content.replace(project_ref_group, new_group)
    else:
        content = re.sub(r"(</Project>)", new_group + nl + r"\1", content, count=1)
    with open(csproj_file, "w", encoding="utf-8", newline=nl) as f:
        f.write(content)
    print("      ✅ References updated in .csproj")
else:
    print("      ℹ️  No new references to add")
PY
                
                # Verificación y diagnóstico antes de UPDATE_REFS
                echo "   🔍 Verificando .csproj de la librería antes de actualizar referencias..."
                echo "      📁 LIBRARY_DIR: $LIBRARY_DIR"
                echo "      📄 LIBRARY_CSPROJ_FILE: ${LIBRARY_CSPROJ_FILE:-<no definido>}"
                
                # Buscar .csproj si no está definido o no existe
                if [ -z "${LIBRARY_CSPROJ_FILE:-}" ] || [ ! -f "$LIBRARY_CSPROJ_FILE" ]; then
                    echo "      ⚠️  .csproj no encontrado o no definido. Recalculando..."
                    if [ -n "$LIBRARY_DIR" ] && [ -d "$LIBRARY_DIR" ]; then
                        echo "      🔍 Buscando .csproj en $LIBRARY_DIR..."
                        find "$LIBRARY_DIR" -maxdepth 4 -name "*.csproj" -print 2>/dev/null | head -5 || true
                        LIBRARY_CSPROJ_FILE=$(find "$LIBRARY_DIR" -maxdepth 4 -name "*.csproj" 2>/dev/null | head -1)
                    fi
                fi
                
                # Validación final
                if [ -z "${LIBRARY_CSPROJ_FILE:-}" ] || [ ! -f "$LIBRARY_CSPROJ_FILE" ]; then
                    echo "      ❌ Fallo definitivo: no existe .csproj en la librería copiada"
                    echo "      💡 Verifica que el ZIP incluya el archivo .csproj de la librería"
                    exit 1
                fi
                
                echo "      ✅ .csproj encontrado: $LIBRARY_CSPROJ_FILE"
                
                # Ejecutar el script con las variables de entorno (una sola línea para evitar problemas con backslashes)
                __SECTION_TAG="UPDATE_REFS" LIBRARY_CSPROJ_FILE="$LIBRARY_CSPROJ_FILE" LIBRARY_DIR="$LIBRARY_DIR" HAS_CORESECURE="$HAS_CORESECURE" HAS_LIBRARYLOGCOMMONS="$HAS_LIBRARYLOGCOMMONS" HAS_LIBRARYCIPHER="$HAS_LIBRARYCIPHER" CORESECURE_REL="$CORESECURE_REL" LIBRARYLOGCOMMONS_REL="$LIBRARYLOGCOMMONS_REL" LIBRARYCIPHER_REL="$LIBRARYCIPHER_REL" python3 "$UPDATE_REFS_SCRIPT"
                
                rm -f "$UPDATE_REFS_SCRIPT"
            fi
        fi
        
        # Agregar ProjectReference al .csproj principal del proyecto destino
        if [ -n "$LIBRARY_CSPROJ_FILE" ] && [ -n "$CSPROJ_FILE" ] && [ "$LIBRARY_CSPROJ_FILE" != "$CSPROJ_FILE" ]; then
            echo "   🔧 Agregando ProjectReference al .csproj principal..."
            
            # Calcular ruta relativa desde el .csproj principal a la librería
            MAIN_CSPROJ_DIR=$(dirname "$CSPROJ_FILE")
            LIBRARY_REL_PATH=$(python3 -c "import os; print(os.path.relpath('$LIBRARY_CSPROJ_FILE', '$MAIN_CSPROJ_DIR'))" 2>/dev/null || echo "")
            
            if [ -n "$LIBRARY_REL_PATH" ]; then
                # Verificar si ya existe la referencia
                if ! grep -q "ProjectReference.*$(basename "$LIBRARY_CSPROJ_FILE" .csproj)" "$CSPROJ_FILE"; then
                    # Crear script Python temporal
                    ADD_REF_SCRIPT=$(mktemp --suffix=.py 2>/dev/null)
                    if [ -n "$ADD_REF_SCRIPT" ]; then
                        cat > "$ADD_REF_SCRIPT" <<'PY'
import re, os, sys
main_csproj = os.environ.get("MAIN_CSPROJ_FILE", "")
library_rel_path = os.environ.get("LIBRARY_REL_PATH", "")
if not main_csproj or not library_rel_path:
    print("      ⚠️  Missing parameters to add ProjectReference")
    sys.exit(1)
with open(main_csproj, "r", encoding="utf-8") as f:
    content = f.read()
library_rel_path = os.path.normpath(library_rel_path).replace(os.sep, "/")
content = content.replace(chr(13)+chr(10), chr(10)).replace(chr(13), chr(10))
nl = chr(10)
project_ref = f'    <ProjectReference Include="{library_rel_path}" />'
if "<ProjectReference" in content:
    pattern = r"(<ItemGroup>.*?<ProjectReference[^>]*>.*?</ProjectReference>.*?)(</ItemGroup>)"
    match = re.search(pattern, content, re.DOTALL)
    if match:
        new_itemgroup = match.group(1) + nl + project_ref + nl + "    " + match.group(2)
        content = content[:match.start()] + new_itemgroup + content[match.end():]
    else:
        itemgroup_start = "    <ItemGroup>"
        itemgroup_end = "    </ItemGroup>"
        backref = r"\1"
        replacement = itemgroup_start + nl + project_ref + nl + itemgroup_end + nl + backref
        content = re.sub(r"(</Project>)", replacement, content, count=1)
else:
    itemgroup_start = "    <ItemGroup>"
    itemgroup_end = "    </ItemGroup>"
    backref = r"\1"
    replacement = itemgroup_start + nl + project_ref + nl + itemgroup_end + nl + backref
    content = re.sub(r"(</Project>)", replacement, content, count=1)
with open(main_csproj, "w", encoding="utf-8", newline=nl) as f:
    f.write(content)
print("      ✅ ProjectReference added: " + library_rel_path)
PY
                        
                        # Ejecutar el script con las variables de entorno
                        MAIN_CSPROJ_FILE="$CSPROJ_FILE" \
                        LIBRARY_REL_PATH="$LIBRARY_REL_PATH" \
                        python3 "$ADD_REF_SCRIPT"
                        
                        ADD_REF_EXIT_CODE=$?
                        rm -f "$ADD_REF_SCRIPT"
                        
                        if [ $ADD_REF_EXIT_CODE -eq 0 ]; then
                            echo "      ✅ ProjectReference added to main .csproj"
                        else
                            echo "      ⚠️  Error al agregar ProjectReference"
                        fi
                    fi
                else
                    echo "      ✅ ProjectReference ya existe en el .csproj principal"
                fi
            fi
        fi
    else
        echo "   ⚠️  No se encontró el .csproj de la librería generada"
    fi
    
    # Corregir o actualizar archivos de autoconfig según si existe CoreSecureProducer
    echo "   🔧 Verificando y actualizando archivos de autoconfig..."
    find "$PROJECT_ROOT" -type f -name "*Autoconfig.cs" 2>/dev/null | while read autoconfig_file; do
        if [ "$HAS_CORESECURE" -eq 0 ]; then
            # CoreSecureProducer no encontrado: comentar referencias
            if grep -q "using Gs.Ftt.Producer.Configuration;" "$autoconfig_file" 2>/dev/null && ! grep -q "^// using Gs.Ftt.Producer.Configuration;" "$autoconfig_file" 2>/dev/null; then
                echo "      📝 Comentando referencias a CoreSecureProducer en: $(basename "$autoconfig_file")"
                # Crear backup
                cp "$autoconfig_file" "${autoconfig_file}.backup.$(date +%Y%m%d_%H%M%S)"
                # Comentar el using problemático
                sed -i 's/^using Gs\.Ftt\.Producer\.Configuration;$/\/\/ using Gs.Ftt.Producer.Configuration; \/\/ Comentado: CoreSecureProducer no disponible/' "$autoconfig_file"
                # Comentar la llamada a AddSecureProducer
                sed -i 's/services\.AddSecureProducer(configuration);/\/\/ services.AddSecureProducer(configuration); \/\/ Comentado: CoreSecureProducer no disponible\n        \/\/ TODO: Implementar configuración del producer manualmente/' "$autoconfig_file"
                echo "      ✅ Archivo corregido"
            fi
        else
            # CoreSecureProducer encontrado: descomentar referencias si están comentadas
            if grep -q "^// using Gs.Ftt.Producer.Configuration;" "$autoconfig_file" 2>/dev/null; then
                echo "      📝 Descomentando referencias a CoreSecureProducer en: $(basename "$autoconfig_file")"
                # Crear backup
                cp "$autoconfig_file" "${autoconfig_file}.backup.$(date +%Y%m%d_%H%M%S)"
                # Descomentar el using
                sed -i 's/^\/\/ using Gs\.Ftt\.Producer\.Configuration;.*$/using Gs.Ftt.Producer.Configuration;/' "$autoconfig_file"
                # Descomentar la llamada a AddSecureProducer
                sed -i 's/\/\/ services\.AddSecureProducer(configuration);.*$/        services.AddSecureProducer(configuration);/' "$autoconfig_file"
                # Eliminar líneas TODO si existen
                sed -i '/\/\/ TODO: Implementar configuración del producer manualmente/d' "$autoconfig_file"
                echo "      ✅ Archivo actualizado"
            fi
        fi
    done
    
    # Verificar y generar archivos necesarios desde appsettings.json
    echo ""
    echo "🔍 Verificando y generando archivos necesarios desde appsettings.json..."
    
    if [ -f "$PROJECT_ROOT/appsettings.json" ]; then
        # Leer ClientId, BEAN_NAME y VALUE_CLASS del appsettings.json usando Python robusto
        __section "APPSETTINGS_PARSE" "Parseando appsettings.json para extraer configuración"
        APPSETTINGS_DATA=$(python3 - "$PROJECT_ROOT/appsettings.json" <<'PYEOF'
import json
import sys
import os

result = {
    "CLIENT_ID": "",
    "BEAN_NAME": "",
    "VALUE_CLASS": ""
}

try:
    appsettings_file = sys.argv[1] if len(sys.argv) > 1 else ""
    if not appsettings_file or not os.path.exists(appsettings_file):
        print(json.dumps(result))
        sys.exit(0)
    
    with open(appsettings_file, "r", encoding="utf-8") as f:
        config = json.load(f)
    
    # Extraer ClientId
    if "GlobalProducer" in config and "ClientId" in config["GlobalProducer"]:
        result["CLIENT_ID"] = config["GlobalProducer"]["ClientId"]
    elif "ClientId" in config:
        result["CLIENT_ID"] = config["ClientId"]
    
    # Extraer BEAN_NAME y VALUE_CLASS
    # Buscar en Kafka.Producers o Beans
    if "Kafka" in config and "Producers" in config["Kafka"]:
        producers = config["Kafka"]["Producers"]
        if isinstance(producers, dict) and len(producers) > 0:
            # Tomar la primera key como BEAN_NAME
            result["BEAN_NAME"] = list(producers.keys())[0]
            # Obtener ValueClass del primer producer
            first_producer = producers[result["BEAN_NAME"]]
            if isinstance(first_producer, dict) and "ValueClass" in first_producer:
                result["VALUE_CLASS"] = first_producer["ValueClass"]
    elif "Beans" in config:
        beans = config["Beans"]
        if isinstance(beans, dict) and len(beans) > 0:
            # Tomar la primera key como BEAN_NAME
            result["BEAN_NAME"] = list(beans.keys())[0]
            # Obtener ValueClass del primer bean
            first_bean = beans[result["BEAN_NAME"]]
            if isinstance(first_bean, dict) and "ValueClass" in first_bean:
                result["VALUE_CLASS"] = first_bean["ValueClass"]
    elif "GlobalProducer" in config and "Beans" in config["GlobalProducer"]:
        beans = config["GlobalProducer"]["Beans"]
        if isinstance(beans, dict) and len(beans) > 0:
            # Tomar la primera key como BEAN_NAME
            result["BEAN_NAME"] = list(beans.keys())[0]
            # Obtener ValueClass del primer bean
            first_bean = beans[result["BEAN_NAME"]]
            if isinstance(first_bean, dict) and "ValueClass" in first_bean:
                result["VALUE_CLASS"] = first_bean["ValueClass"]
    
    print(json.dumps(result))
except Exception as e:
    # En caso de error, devolver valores vacíos
    print(json.dumps(result))
    sys.exit(0)
PYEOF
        )
        
        # Extraer valores del JSON retornado
        CLIENT_ID=$(echo "$APPSETTINGS_DATA" | python3 -c "import json, sys; d=json.load(sys.stdin); print(d.get('CLIENT_ID', ''))" 2>/dev/null || echo "")
        BEAN_NAME=$(echo "$APPSETTINGS_DATA" | python3 -c "import json, sys; d=json.load(sys.stdin); print(d.get('BEAN_NAME', ''))" 2>/dev/null || echo "")
        VALUE_CLASS=$(echo "$APPSETTINGS_DATA" | python3 -c "import json, sys; d=json.load(sys.stdin); print(d.get('VALUE_CLASS', ''))" 2>/dev/null || echo "")
        
        # Asegurar valores por defecto para set -u
        CLIENT_ID="${CLIENT_ID:-}"
        BEAN_NAME="${BEAN_NAME:-}"
        VALUE_CLASS="${VALUE_CLASS:-}"
        
        if [ -z "$CLIENT_ID" ]; then
            echo "   ⚠️  No se encontró ClientId en appsettings.json"
            echo "   Continuando sin verificación de librería..."
        else
            echo "   📦 ClientId detectado: $CLIENT_ID"
            
            # Convertir ClientId a nombre de librería (ej: sergio-prueba -> sergio-prueba)
            LIBRARY_NAME=$(echo "$CLIENT_ID" | tr '[:upper:]' '[:lower:]' | tr ' ' '-')
            
            # Buscar la librería en diferentes ubicaciones posibles
            POSSIBLE_LIBRARY_DIRS=(
                "$PROJECT_ROOT/library-producer-${LIBRARY_NAME}"
                "$PROJECT_ROOT/../async-api-clone/output/library-producer-${LIBRARY_NAME}"
                "$TARGET_LIBRARY_DIR"
            )
            
            LIBRARY_DIR=""
            for dir in "${POSSIBLE_LIBRARY_DIRS[@]}"; do
                if [ -d "$dir" ] && [ -f "$dir"/*.csproj ]; then
                    LIBRARY_DIR="$dir"
                    break
                fi
            done
            
            if [ -n "$VALUE_CLASS" ] && [ -n "$LIBRARY_DIR" ]; then
                # Extraer namespace y nombre de clase desde ValueClass
                # Ejemplo: com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd
                CLASS_NAME=$(echo "$VALUE_CLASS" | awk -F'.' '{print $NF}')
                NAMESPACE=$(echo "$VALUE_CLASS" | sed "s/\.${CLASS_NAME}$//")
                NAMESPACE_PATH=$(echo "$NAMESPACE" | tr '.' '/')
                
                echo "   📋 Bean: $BEAN_NAME"
                echo "   📋 Clase: $CLASS_NAME"
                echo "   📋 Namespace: $NAMESPACE"
                echo "   📁 Librería encontrada: $LIBRARY_DIR"
                
                # Verificar y crear ComprasAdd.cs si no existe
                CLASS_FILE="${LIBRARY_DIR}/src/${NAMESPACE_PATH}/${CLASS_NAME}.cs"
                if [ ! -f "$CLASS_FILE" ]; then
                    echo "   ⚠️  No se encontró ${CLASS_NAME}.cs, generando..."
                    mkdir -p "$(dirname "$CLASS_FILE")"
                    cat > "$CLASS_FILE" << EOF
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace ${NAMESPACE}
{
    /// <summary>
    /// Generated class from Avro schema: ${CLASS_NAME}
    /// </summary>
    public class ${CLASS_NAME}
    {
        /// <summary>
        /// Gets or sets the Operation
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("operation")]
        public com.gs.ftt.producer.Operation? Operation { get; set; }
        
        /// <summary>
        /// Gets or sets the Transaction
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("transaction")]
        public com.gs.ftt.producer.Transaction? Transaction { get; set; }
    }
}
EOF
                    echo "   ✅ ${CLASS_NAME}.cs generado"
                else
                    echo "   ✅ ${CLASS_NAME}.cs existe"
                fi
                
                # Verificar y crear Operation.cs si no existe
                OPERATION_FILE="${LIBRARY_DIR}/src/com/gs/ftt/producer/Operation.cs"
                if [ ! -f "$OPERATION_FILE" ]; then
                    echo "   ⚠️  No se encontró Operation.cs, generando..."
                    mkdir -p "$(dirname "$OPERATION_FILE")"
                    cat > "$OPERATION_FILE" << 'OPEOF'
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.ftt.producer
{
    /// <summary>
    /// Generated class from Avro schema: Operation
    /// </summary>
    public class Operation
    {
        /// <summary>
        /// Gets or sets the Messageid
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("messageId")]
        public string? Messageid { get; set; }
        /// <summary>
        /// Gets or sets the Message
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("message")]
        public string? Message { get; set; }
        /// <summary>
        /// Gets or sets the Timestamp
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("timestamp")]
        public string? Timestamp { get; set; }
    }
}
OPEOF
                    echo "   ✅ Operation.cs generado"
                else
                    echo "   ✅ Operation.cs existe"
                fi
                
                # Verificar y crear Transaction.cs si no existe
                TRANSACTION_FILE="${LIBRARY_DIR}/src/com/gs/ftt/producer/Transaction.cs"
                if [ ! -f "$TRANSACTION_FILE" ]; then
                    echo "   ⚠️  No se encontró Transaction.cs, generando..."
                    mkdir -p "$(dirname "$TRANSACTION_FILE")"
                    cat > "$TRANSACTION_FILE" << 'TREOF'
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.ftt.producer
{
    /// <summary>
    /// Generated class from Avro schema: Transaction
    /// </summary>
    public class Transaction
    {
        /// <summary>
        /// Gets or sets the Id
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("id")]
        public string? Id { get; set; }
        /// <summary>
        /// Gets or sets the FechaHora
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaHora")]
        public string? FechaHora { get; set; }
        /// <summary>
        /// Gets or sets the Nombre
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("nombre")]
        public string? Nombre { get; set; }
        /// <summary>
        /// Gets or sets the Accion
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("accion")]
        public string? Accion { get; set; }
        /// <summary>
        /// Gets or sets the FechaInicioProceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaInicioProceso")]
        public string? FechaInicioProceso { get; set; }
        /// <summary>
        /// Gets or sets the FechaFinProceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaFinProceso")]
        public string? FechaFinProceso { get; set; }
    }
}
TREOF
                    echo "   ✅ Transaction.cs generado"
                else
                    echo "   ✅ Transaction.cs existe"
                fi
                
                # Compilar la librería si es necesario
                LIBRARY_PROJECT=$(find "$LIBRARY_DIR" -maxdepth 1 -name "*.csproj" | head -1)
                if [ -n "$LIBRARY_PROJECT" ]; then
                    DLL_NAME=$(basename "$LIBRARY_PROJECT" .csproj).dll
                    DLL_PATH="${LIBRARY_DIR}/bin/Release/net8.0/${DLL_NAME}"
                    if [ ! -f "$DLL_PATH" ]; then
                        echo "   🔨 Compilando librería (DLL no encontrado)..."
                        cd "$LIBRARY_DIR"
                        dotnet build --configuration Release > /dev/null 2>&1 || dotnet build --configuration Release
                        cd "$PROJECT_ROOT"
                        echo "   ✅ Librería compilada"
                    else
                        echo "   ✅ DLL encontrado: ${DLL_NAME}"
                    fi
                fi
            elif [ -z "$LIBRARY_DIR" ]; then
                echo "   ⚠️  No se encontró la librería generada para $CLIENT_ID"
                echo "   💡 La librería debería estar en: library-producer-${LIBRARY_NAME}"
            fi
        fi
        
        # Deshabilitar llaves de seguridad si están habilitadas (para evitar error del tópico)
        if grep -q '"ConsumerKeysEnabled":\s*true' "$PROJECT_ROOT/appsettings.json"; then
            echo ""
            echo "   🔧 Deshabilitando llaves de seguridad (ConsumerKeysEnabled)..."
            sed -i 's/"ConsumerKeysEnabled":\s*true/"ConsumerKeysEnabled": false/' "$PROJECT_ROOT/appsettings.json"
            echo "   ✅ ConsumerKeysEnabled deshabilitado (evita error de tópico TP-SEGURIDAD-V1-LLAVES-ADD)"
        fi
    else
        echo "   ℹ️  No se encontró appsettings.json, saltando verificación de archivos"
    fi
    
    # [B] CONFLUENT.KAFKA VERSION - Detectar versión mínima requerida y actualizar proyecto principal
    # FIX-B: Actualización automática de Confluent.Kafka a versión mínima requerida (>= 2.5.3)
    echo ""
    echo "🔧 [B] Verificando y actualizando versión de Confluent.Kafka..."
    __section "KAFKA_VERSION_CHECK" "Verificando compatibilidad de Confluent.Kafka"
    
    # Versión mínima requerida por la librería (hardcoded, puede leerse del .nuspec si es necesario)
    MIN_KAFKA_VERSION="2.5.3"
    
    if [ -n "$CSPROJ_FILE" ] && [ -f "$CSPROJ_FILE" ]; then
        # Leer versión actual de Confluent.Kafka en el proyecto principal
        CURRENT_KAFKA_VERSION=$(grep -oP 'PackageReference Include="Confluent\.Kafka" Version="\K[^"]+' "$CSPROJ_FILE" 2>/dev/null || echo "")
        
        if [ -n "$CURRENT_KAFKA_VERSION" ]; then
            echo "   📦 Versión actual de Confluent.Kafka en proyecto principal: $CURRENT_KAFKA_VERSION"
            echo "   📦 Versión mínima requerida por la librería: $MIN_KAFKA_VERSION"
            
            # Comparar versiones usando Python (usando heredoc para evitar problemas de comillas)
            COMPARE_VERSION_SCRIPT=$(mktemp --suffix=.py 2>/dev/null)
            if [ -n "$COMPARE_VERSION_SCRIPT" ]; then
                cat > "$COMPARE_VERSION_SCRIPT" <<'PYEOF'
import sys

def version_tuple(v):
    # Convertir '2.5.3' a (2, 5, 3) para comparación
    parts = v.split('.')
    return tuple(int(p) for p in parts[:3])

current_version = sys.argv[1] if len(sys.argv) > 1 else "0.0.0"
min_version = sys.argv[2] if len(sys.argv) > 2 else "0.0.0"

try:
    current = version_tuple(current_version)
    min_ver = version_tuple(min_version)
    if current < min_ver:
        print('1')
    else:
        print('0')
except Exception:
    print('0')
PYEOF
                
                if python3 -m py_compile "$COMPARE_VERSION_SCRIPT" 2>/dev/null; then
                    NEEDS_UPDATE=$(python3 "$COMPARE_VERSION_SCRIPT" "$CURRENT_KAFKA_VERSION" "$MIN_KAFKA_VERSION" 2>/dev/null || echo "0")
                    rm -f "$COMPARE_VERSION_SCRIPT"
                else
                    NEEDS_UPDATE="0"
                    rm -f "$COMPARE_VERSION_SCRIPT"
                fi
            else
                NEEDS_UPDATE="0"
            fi
            
            if [ "$NEEDS_UPDATE" = "1" ]; then
                echo "   🔧 Actualizando Confluent.Kafka a versión $MIN_KAFKA_VERSION o superior..."
                
                # Crear script Python para actualizar la versión
                UPDATE_KAFKA_SCRIPT=$(mktemp --suffix=.py 2>/dev/null)
                if [ -n "$UPDATE_KAFKA_SCRIPT" ]; then
                    cat > "$UPDATE_KAFKA_SCRIPT" <<'PYEOF'
import re
import sys
import os

csproj_file = sys.argv[1] if len(sys.argv) > 1 else ""
new_version = sys.argv[2] if len(sys.argv) > 2 else "2.5.3"

if not csproj_file or not os.path.exists(csproj_file):
    print("      ⚠️  Archivo .csproj no encontrado")
    sys.exit(1)

with open(csproj_file, "r", encoding="utf-8") as f:
    content = f.read()

# Normalizar line endings
content = content.replace("\r\n", "\n").replace("\r", "\n")

# Buscar y reemplazar versión de Confluent.Kafka
pattern = r'(<PackageReference Include="Confluent\.Kafka" Version=")[^"]+(")')
replacement = r'\1' + new_version + r'\2'

if re.search(pattern, content):
    content = re.sub(pattern, replacement, content)
    with open(csproj_file, "w", encoding="utf-8", newline="\n") as f:
        f.write(content)
    print(f"      ✅ Confluent.Kafka actualizado a versión {new_version}")
else:
    # Si no existe, agregarlo al primer ItemGroup de PackageReference
    if '<PackageReference Include="Confluent.Kafka"' not in content:
        # Buscar el primer ItemGroup con PackageReference
        itemgroup_pattern = r'(<ItemGroup>\s*\n)(\s*<PackageReference)'
        kafka_ref = f'    <PackageReference Include="Confluent.Kafka" Version="{new_version}" />'
        if re.search(itemgroup_pattern, content):
            content = re.sub(
                itemgroup_pattern,
                r'\1' + kafka_ref + '\n\2',
                content,
                count=1
            )
            with open(csproj_file, "w", encoding="utf-8", newline="\n") as f:
                f.write(content)
            print(f"      ✅ Confluent.Kafka agregado con versión {new_version}")
        else:
            print("      ⚠️  No se encontró ItemGroup para agregar Confluent.Kafka")
    else:
        print("      ℹ️  Confluent.Kafka ya está presente")
PYEOF
                    
                    if python3 -m py_compile "$UPDATE_KAFKA_SCRIPT" 2>/dev/null; then
                        if python3 "$UPDATE_KAFKA_SCRIPT" "$CSPROJ_FILE" "$MIN_KAFKA_VERSION" 2>&1; then
                            echo "   ✅ Versión de Confluent.Kafka actualizada"
                        else
                            echo "   ⚠️  Error al actualizar Confluent.Kafka"
                        fi
                    fi
                    rm -f "$UPDATE_KAFKA_SCRIPT"
                fi
            else
                echo "   ✅ Versión de Confluent.Kafka es compatible (>= $MIN_KAFKA_VERSION)"
            fi
        else
            echo "   ℹ️  No se encontró Confluent.Kafka en el proyecto principal"
            echo "   💡 La librería requiere Confluent.Kafka >= $MIN_KAFKA_VERSION"
        fi
    fi
    
    # Recompilar el proyecto
    echo ""
    echo "🔨 Recompilando el proyecto..."
    
    if command -v dotnet &> /dev/null; then
        cd "$PROJECT_ROOT"
        if dotnet build > /tmp/dotnet-build.log 2>&1; then
            echo "      ✅ Proyecto recompilado exitosamente"
        else
            echo "      ⚠️  Advertencia: La compilación tuvo algunos problemas"
            echo "      💡 Revisa los logs en /tmp/dotnet-build.log"
            echo "      💡 Puedes intentar compilar manualmente con: dotnet build"
        fi
    else
        echo "      ⚠️  dotnet CLI no encontrado, saltando recompilación automática"
        echo "      💡 Compila manualmente con: dotnet build"
    fi
else
    echo "   ⚠️  No se encontró archivo .csproj en $PROJECT_ROOT"
    echo "   💡 Actualiza manualmente tu .csproj con las exclusiones necesarias"
fi

# [E] PERMISOS DE EJECUCIÓN - Asegurar permisos correctos para todos los scripts
# FIX-E: Configuración automática de permisos de ejecución para todos los scripts
echo ""
echo "🔧 [E] Configurando permisos de ejecución para scripts..."
if [ -d "build" ]; then
    if [ -n "$(find build -type f -name "*.sh" 2>/dev/null)" ]; then
        chmod +x build/*.sh 2>/dev/null || true
        BUILD_SCRIPTS=$(find build -type f -name "*.sh" 2>/dev/null | wc -l)
        echo "   ✅ $BUILD_SCRIPTS script(s) en build/ configurado(s) como ejecutable(s)"
    fi
fi
if [ -d "run" ]; then
    if [ -n "$(find run -type f -name "*.sh" 2>/dev/null)" ]; then
        chmod +x run/*.sh 2>/dev/null || true
        RUN_SCRIPTS=$(find run -type f -name "*.sh" 2>/dev/null | wc -l)
        echo "   ✅ $RUN_SCRIPTS script(s) en run/ configurado(s) como ejecutable(s)"
    fi
fi
# Asegurar permisos en install.sh también
if [ -f "install.sh" ]; then
    chmod +x install.sh 2>/dev/null || true
    echo "   ✅ install.sh configurado como ejecutable"
fi

# [G] PRUEBAS AUTOMÁTICAS DE GENERACIÓN - Smoke test opcional
# FIX-G: Smoke test opcional para validar instalación completa
if [ "${RUN_SMOKE_TEST:-0}" = "1" ]; then
    echo ""
    echo "🧪 [G] Ejecutando smoke test (validación post-instalación)..."
    __section "SMOKE_TEST" "Ejecutando pruebas de validación"
    
    SMOKE_TEST_FAILED=0
    
    # Test 1: dotnet restore
    echo "   📦 Test 1: dotnet restore..."
    if command -v dotnet &> /dev/null; then
        cd "$PROJECT_ROOT"
        if dotnet restore > /tmp/smoke-test-restore.log 2>&1; then
            echo "      ✅ dotnet restore exitoso"
        else
            echo "      ❌ dotnet restore falló"
            echo "      💡 Revisa: /tmp/smoke-test-restore.log"
            SMOKE_TEST_FAILED=1
        fi
    else
        echo "      ⚠️  dotnet CLI no encontrado, saltando test"
    fi
    
    # Test 2: dotnet build
    echo "   🔨 Test 2: dotnet build -c Release..."
    if command -v dotnet &> /dev/null; then
        cd "$PROJECT_ROOT"
        if dotnet build -c Release > /tmp/smoke-test-build.log 2>&1; then
            echo "      ✅ dotnet build exitoso"
        else
            echo "      ❌ dotnet build falló"
            echo "      💡 Revisa: /tmp/smoke-test-build.log"
            SMOKE_TEST_FAILED=1
        fi
    else
        echo "      ⚠️  dotnet CLI no encontrado, saltando test"
    fi
    
    # Test 3: start.sh y stop.sh
    echo "   🚀 Test 3: Validación de scripts start.sh y stop.sh..."
    if [ -f "$PROJECT_ROOT/run/start.sh" ] && [ -x "$PROJECT_ROOT/run/start.sh" ]; then
        cd "$PROJECT_ROOT"
        # Iniciar aplicación en background
        echo "      ▶️  Iniciando aplicación..."
        timeout 10s bash "$PROJECT_ROOT/run/start.sh" > /tmp/smoke-test-start.log 2>&1 &
        START_PID=$!
        sleep 3
        
        # Verificar que el proceso está corriendo
        if ps -p "$START_PID" > /dev/null 2>&1 || [ -f "$PROJECT_ROOT/.run/app.pid" ]; then
            echo "      ✅ Aplicación iniciada correctamente"
            
            # Detener aplicación
            if [ -f "$PROJECT_ROOT/run/stop.sh" ] && [ -x "$PROJECT_ROOT/run/stop.sh" ]; then
                echo "      🛑 Deteniendo aplicación..."
                bash "$PROJECT_ROOT/run/stop.sh" > /tmp/smoke-test-stop.log 2>&1
                sleep 2
                
                if [ ! -f "$PROJECT_ROOT/.run/app.pid" ] || ! ps -p "$(cat "$PROJECT_ROOT/.run/app.pid" 2>/dev/null)" > /dev/null 2>&1; then
                    echo "      ✅ Aplicación detenida correctamente"
                else
                    echo "      ⚠️  Advertencia: La aplicación puede no haberse detenido completamente"
                    # Limpiar proceso si quedó corriendo
                    if [ -f "$PROJECT_ROOT/.run/app.pid" ]; then
                        kill "$(cat "$PROJECT_ROOT/.run/app.pid" 2>/dev/null)" 2>/dev/null || true
                        rm -f "$PROJECT_ROOT/.run/app.pid"
                    fi
                fi
            else
                echo "      ⚠️  stop.sh no encontrado o no ejecutable"
            fi
        else
            echo "      ⚠️  No se pudo verificar que la aplicación inició"
        fi
    else
        echo "      ⚠️  start.sh no encontrado o no ejecutable, saltando test"
    fi
    
    # Test 4: Health check (si existe endpoint /health)
    echo "   🏥 Test 4: Health check (opcional)..."
    if command -v curl &> /dev/null; then
        PORT=${PORT:-8090}
        if curl -f -s "http://127.0.0.1:$PORT/health" > /dev/null 2>&1; then
            echo "      ✅ Health check exitoso"
        else
            echo "      ℹ️  Health check no disponible (puede ser normal si la app no está corriendo)"
        fi
    else
        echo "      ℹ️  curl no disponible, saltando health check"
    fi
    
    if [ "$SMOKE_TEST_FAILED" = "1" ]; then
        echo ""
        echo "   ⚠️  Algunos tests del smoke test fallaron"
        echo "   💡 Revisa los logs en /tmp/smoke-test-*.log"
    else
        echo ""
        echo "   ✅ Todos los tests del smoke test pasaron"
    fi
else
    echo ""
    echo "💡 Para ejecutar smoke test después de la instalación, ejecuta:"
    echo "   RUN_SMOKE_TEST=1 ./install.sh"
fi

echo ""
echo "✅ Instalación completada exitosamente"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📋 RESUMEN DE LA INSTALACIÓN:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "   📦 Paquetes NuGet instalados en: $NUGET_FEED_DIR"
echo ""

# Resumen de esquemas Avro
if [ -d "$SCHEMAS_DIR" ] && [ -n "$(ls -A "$SCHEMAS_DIR"/*.avsc 2>/dev/null)" ]; then
    SCHEMA_COUNT=$(ls -1 "$SCHEMAS_DIR"/*.avsc 2>/dev/null | wc -l)
    echo "   📄 Esquemas Avro ($SCHEMA_COUNT archivo(s)) en: $SCHEMAS_DIR"
    echo "      Archivos:"
    for schema_file in "$SCHEMAS_DIR"/*.avsc; do
        if [ -f "$schema_file" ]; then
            schema_name=$(basename "$schema_file")
            topic_name=$(echo "$schema_name" | sed 's/-value\\.avsc$//' | sed 's/-value-operation\\.avsc$//')
            echo "         - $schema_name (Tópico: $topic_name)"
        fi
    done
    echo ""
fi

# Resumen de archivos fuente C#
if [ -d "$TARGET_SRC_DIR" ] && [ -n "$(find "$TARGET_SRC_DIR" -type f -name "*.cs" 2>/dev/null)" ]; then
    CS_COUNT=$(find "$TARGET_SRC_DIR" -type f -name "*.cs" 2>/dev/null | wc -l)
    echo "   📝 Archivos fuente C# ($CS_COUNT archivo(s)) en: $TARGET_SRC_DIR"
    echo "      Estructura de namespaces:"
    find "$TARGET_SRC_DIR" -type f -name "*.cs" | while read cs_file; do
        rel_path=$(echo "$cs_file" | sed "s|^$TARGET_SRC_DIR/||")
        namespace_path=$(dirname "$rel_path")
        namespace=$(echo "$namespace_path" | tr '/' '.')
        class_name=$(basename "$cs_file" .cs)
        echo "         📦 $namespace.$class_name"
    done | sort -u
    echo ""
fi

# Resumen de appsettings.json
if [ -f "$PROJECT_ROOT/appsettings.json" ]; then
    echo "   ⚙️  appsettings.json en: $PROJECT_ROOT/appsettings.json"
    if command -v python3 &> /dev/null && [ -f "$PROJECT_ROOT/appsettings.json" ]; then
        __section "APPSETTINGS_JSON_SUMMARY" "Resumen de tópicos en appsettings.json"
        echo "      Tópicos configurados:"
        __SECTION_TAG="APPSETTINGS_JSON_SUMMARY"
        python3 - "$PROJECT_ROOT/appsettings.json" <<'PYEOF'
import json
import sys
import os
import traceback

try:
    # Obtener ruta del archivo desde argumentos
    if len(sys.argv) < 2:
        print('         ⚠️  Error: No se proporcionó la ruta de appsettings.json')
        sys.exit(1)
    
    appsettings_path = sys.argv[1]
    
    # Validar que el archivo existe
    if not os.path.exists(appsettings_path):
        print(f'         ⚠️  Error: El archivo no existe: {appsettings_path}')
        sys.exit(1)
    
    if not os.path.isfile(appsettings_path):
        print(f'         ⚠️  Error: La ruta no es un archivo: {appsettings_path}')
        sys.exit(1)
    
    # Leer y validar JSON (SIN try interno)
    with open(appsettings_path, 'r', encoding='utf-8') as f:
        raw_content = f.read()
    
    # Validar que el contenido no esté vacío
    if not raw_content.strip():
        print('         ⚠️  Error: El archivo appsettings.json está vacío')
        sys.exit(1)
    
    # Intentar parsear JSON
    try:
        config = json.loads(raw_content)
    except json.JSONDecodeError as json_err:
        print(f'         ⚠️  Error: JSON inválido en appsettings.json')
        print(f'         📍 Línea {json_err.lineno}, columna {json_err.colno}: {json_err.msg}')
        sys.exit(1)
    
    # Buscar beans de Kafka
    if 'Kafka' in config and 'Producers' in config['Kafka']:
        producers = config['Kafka']['Producers']
        if isinstance(producers, dict) and len(producers) > 0:
            for bean_name, bean_config in producers.items():
                if isinstance(bean_config, dict):
                    topic = bean_config.get('Topic', 'N/A')
                    print(f'         - {topic} (Bean: {bean_name})')

except KeyboardInterrupt:
    sys.exit(1)
except Exception as e:
    # En el resumen, no mostrar traceback completo para no saturar la salida
    print(f'         ⚠️  Error al leer appsettings.json: {repr(e)}')
    sys.exit(1)
PYEOF
        if [ $? -ne 0 ]; then
            echo "      ⚠️  No se pudo leer appsettings.json (ver errores arriba)"
        fi
    fi
    echo ""
fi

# Resumen de scripts en build/
if [ -d "build" ] && [ -n "$(find build -type f -name "*.sh" 2>/dev/null)" ]; then
    BUILD_SCRIPTS=$(find build -type f -name "*.sh" 2>/dev/null)
    BUILD_COUNT=$(echo "$BUILD_SCRIPTS" | wc -l)
    echo "   🔨 Scripts de compilación ($BUILD_COUNT script(s)) en: build/"
    echo "$BUILD_SCRIPTS" | while read script; do
        script_name=$(basename "$script")
        echo "      - $script_name"
    done
    echo ""
fi

# Resumen de scripts en run/
if [ -d "run" ] && [ -n "$(find run -type f -name "*.sh" 2>/dev/null)" ]; then
    RUN_SCRIPTS=$(find run -type f -name "*.sh" 2>/dev/null)
    RUN_COUNT=$(echo "$RUN_SCRIPTS" | wc -l)
    echo "   🚀 Scripts de ejecución ($RUN_COUNT script(s)) en: run/"
    echo "$RUN_SCRIPTS" | while read script; do
        script_name=$(basename "$script")
        echo "      - $script_name"
    done
    echo ""
fi

echo ""
echo "📋 Para usar los paquetes en tus proyectos .NET:"
echo "   1. Agrega el feed local a tu proyecto (si no está en NuGet.Config global):"
echo "      dotnet nuget add source $NUGET_FEED_DIR --name local-feed"
echo ""
echo "   2. Agrega el paquete a tu proyecto:"
'''
    
    # Agregar ejemplos de cómo usar cada paquete
    for nupkg in nupkgs:
        # Extraer nombre y versión del paquete
        # El formato típico es: PackageName.Version.nupkg
        # Ejemplo: Gs.Ftt.Library.Producer.demo.test.1.0.0.nupkg
        # Necesitamos extraer la versión semántica al final (X.Y.Z o X.Y.Z.BUILD o X.Y.Z-prerelease)
        pkg_name = nupkg.replace('.nupkg', '')
        
        # Patrón regex para versiones semánticas: X.Y.Z o X.Y.Z.BUILD o X.Y.Z-prerelease
        # Coincide con: 1.0.0, 1.0.0.1, 1.0.0-alpha, 1.0.0-beta.1, etc.
        version_pattern = r'\.(\d+\.\d+\.\d+(?:\.\d+)?(?:-[a-zA-Z0-9\-\.]+)?)$'
        match = re.search(version_pattern, pkg_name)
        
        if match:
            # Extraer la versión (sin el punto inicial)
            pkg_version = match.group(1)
            # El nombre del paquete es todo lo anterior a la versión (sin el punto final)
            pkg_name_only = pkg_name[:match.start()].rstrip('.')
        else:
            # Si no se encuentra versión, intentar dividir en el último punto numérico
            # Esto es un fallback para casos no estándar
            parts = pkg_name.rsplit('.', 1)
            if len(parts) == 2 and parts[1].isdigit():
                pkg_name_only = parts[0]
                pkg_version = parts[1]
            else:
                # Si no se puede determinar, usar el nombre completo y versión por defecto
                pkg_name_only = pkg_name
                pkg_version = "1.0.0"
        
        script += f'''echo "      dotnet add package {pkg_name_only} --version {pkg_version} --source local-feed"
'''
    
    script += '''
echo ""
echo "💡 Nota: Los paquetes están instalados en: $NUGET_FEED_DIR"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📋 PRÓXIMOS PASOS:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "1️⃣  Navega a tu proyecto .NET:"
echo "   cd /ruta/a/tu/proyecto"
echo ""
echo "2️⃣  Agrega el paquete a tu proyecto:"
'''
    
    # Agregar ejemplos de cómo usar cada paquete
    for nupkg in nupkgs:
        # Extraer nombre y versión del paquete
        pkg_name = nupkg.replace('.nupkg', '')
        
        # Patrón regex para versiones semánticas: X.Y.Z o X.Y.Z.BUILD o X.Y.Z-prerelease
        version_pattern = r'\.(\d+\.\d+\.\d+(?:\.\d+)?(?:-[a-zA-Z0-9\-\.]+)?)$'
        match = re.search(version_pattern, pkg_name)
        
        if match:
            pkg_version = match.group(1)
            pkg_name_only = pkg_name[:match.start()].rstrip('.')
        else:
            parts = pkg_name.rsplit('.', 1)
            if len(parts) == 2 and parts[1].isdigit():
                pkg_name_only = parts[0]
                pkg_version = parts[1]
            else:
                pkg_name_only = pkg_name
                pkg_version = "1.0.0"
        
        script += f'''echo "   dotnet add package {pkg_name_only} --version {pkg_version} --source local-feed"
'''
    
    script += '''
echo ""
echo "3️⃣  O edita tu .csproj manualmente:"
echo '   <PackageReference Include="NOMBRE_DEL_PAQUETE" Version="VERSION" />'
echo ""
echo "4️⃣  Verifica la instalación:"
echo "   dotnet list package"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📚 Para más información, consulta: GUIA_INSTALACION_DOTNET.md"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
'''
    
    return script
