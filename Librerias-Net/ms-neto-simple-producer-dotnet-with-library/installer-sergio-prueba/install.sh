#!/bin/bash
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

# Obtener el directorio donde está el script (donde están los .nupkg)
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
NUGET_FEED_DIR="$HOME/.nuget/local-feed"
NUGET_CONFIG="$HOME/.nuget/NuGet/NuGet.Config"

echo "📦 Instalando paquetes NuGet en feed local..."
echo "   📍 Feed local: $NUGET_FEED_DIR"

# Crear directorio del feed local si no existe
mkdir -p "$NUGET_FEED_DIR"

# Copiar cada paquete .nupkg al feed local

echo "  📥 Instalando Gs.Ftt.Library.Producer.sergio.prueba.0.0.1.nupkg..."
if [ -f "$SCRIPT_DIR/Gs.Ftt.Library.Producer.sergio.prueba.0.0.1.nupkg" ]; then
    cp "$SCRIPT_DIR/Gs.Ftt.Library.Producer.sergio.prueba.0.0.1.nupkg" "$NUGET_FEED_DIR/"
    echo "    ✅ Gs.Ftt.Library.Producer.sergio.prueba.0.0.1.nupkg copiado al feed local"
else
    echo "    ❌ Error: No se encontró Gs.Ftt.Library.Producer.sergio.prueba.0.0.1.nupkg en $SCRIPT_DIR"
    exit 1
fi

# Agregar el feed local como fuente de NuGet si no existe
echo ""
echo "🔧 Configurando fuente de NuGet..."

# Verificar si NuGet.Config existe
if [ ! -f "$NUGET_CONFIG" ]; then
    # Crear directorio si no existe
    mkdir -p "$(dirname "$NUGET_CONFIG")"
    # Crear NuGet.Config básico
    cat > "$NUGET_CONFIG" << 'EOF'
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
            topic_name=$(echo "$schema_name" | sed 's/-value\.avsc$//' | sed 's/-value-operation\.avsc$//')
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
        echo "      📋 Tópicos configurados en appsettings.json:"
        python3 -c "
import json
import sys
import os

appsettings_path = sys.argv[1]
if os.path.exists(appsettings_path):
    try:
        with open(appsettings_path, 'r', encoding='utf-8') as f:
            config = json.load(f)
        
        # Buscar beans de Kafka
        if 'Kafka' in config and 'Producers' in config['Kafka']:
            for bean_name, bean_config in config['Kafka']['Producers'].items():
                topic = bean_config.get('Topic', 'N/A')
                value_class = bean_config.get('ValueClass', 'N/A')
                print(f'         - Bean: {bean_name}')
                print(f'           📌 Tópico: {topic}')
                print(f'           📦 ValueClass: {value_class}')
    except Exception as e:
        print(f'         ⚠️  Error al leer appsettings.json: {e}')
" "$SCRIPT_DIR/appsettings.json" 2>/dev/null || echo "      ⚠️  No se pudo leer appsettings.json"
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

# Actualizar .csproj para excluir carpetas que causan conflictos
echo ""
echo "🔧 Actualizando .csproj para excluir carpetas conflictivas..."

# Buscar archivo .csproj en el proyecto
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
    if grep -q "<!-- Exclude source files from installer and extracted ZIP -->" "$CSPROJ_FILE"; then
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
            
            # Si se pudo crear el archivo temporal, crear el script Python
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

# Normalizar EOL sin strings con \n o \r
content = content.replace(chr(13) + chr(10), chr(10)).replace(chr(13), chr(10))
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
            # Fallback: usar sed (compatible con GNU sed)
            if grep -q "</Project>" "$CSPROJ_FILE"; then
                # Crear un archivo temporal con las exclusiones
                EXCLUSIONS_TEMP=$(mktemp)
                cat > "$EXCLUSIONS_TEMP" << 'EXCLUSIONS_EOF'
  <ItemGroup>
    <!-- Excluir archivos fuente del installer y del ZIP extraído -->
    <!-- Estos archivos ya están compilados en el paquete NuGet -->
    <Compile Remove="src/**/*.cs" />
    <Compile Remove="installer-demo-test/src/**/*.cs" />
    <Compile Remove="installer-neto-prueba/src/**/*.cs" />
    <Compile Remove="kafka-consumer/**/*.cs" />
    <Content Remove="src/**/*" />
    <Content Remove="installer-demo-test/src/**/*" />
    <Content Remove="installer-neto-prueba/src/**/*" />
    <Content Remove="kafka-consumer/**/*" />
  </ItemGroup>
EXCLUSIONS_EOF
                
                # Insertar antes de </Project>
                CSPROJ_TEMP=$(mktemp)
                awk -v exclusions="$EXCLUSIONS_TEMP" '
                    /<\/Project>/ {
                        while ((getline line < exclusions) > 0) {
                            print line
                        }
                        close(exclusions)
                    }
                    { print }
                ' "$CSPROJ_FILE" > "$CSPROJ_TEMP" && mv "$CSPROJ_TEMP" "$CSPROJ_FILE"
                rm -f "$EXCLUSIONS_TEMP"
                echo "      ✅ Exclusiones agregadas al .csproj (usando awk)"
            else
                # Si no hay </Project>, agregar al final
                cat >> "$CSPROJ_FILE" << 'EOF'
  <ItemGroup>
    <!-- Excluir archivos fuente del installer y del ZIP extraído -->
    <!-- Estos archivos ya están compilados en el paquete NuGet -->
    <Compile Remove="src/**/*.cs" />
    <Compile Remove="installer-demo-test/src/**/*.cs" />
    <Compile Remove="installer-neto-prueba/src/**/*.cs" />
    <Compile Remove="kafka-consumer/**/*.cs" />
    <Content Remove="src/**/*" />
    <Content Remove="installer-demo-test/src/**/*" />
    <Content Remove="installer-neto-prueba/src/**/*" />
    <Content Remove="kafka-consumer/**/*" />
  </ItemGroup>
</Project>
EOF
                echo "      ✅ Exclusiones agregadas al .csproj"
            fi
        fi
    fi
    
    # Limpiar archivos generados
    echo ""
    echo "🧹 Limpiando archivos generados..."
    
    # Limpiar archivos específicos de obj/Release
    if [ -d "$PROJECT_ROOT/obj/Release" ]; then
        find "$PROJECT_ROOT/obj/Release" -name ".NETCoreApp,Version=*.AssemblyAttributes.cs" -delete 2>/dev/null || true
        find "$PROJECT_ROOT/obj/Release" -name "*.AssemblyInfo.cs" -delete 2>/dev/null || true
        echo "      ✅ Archivos generados en obj/Release limpiados"
    fi
    
    # Ejecutar dotnet clean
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
            topic_name=$(echo "$schema_name" | sed 's/-value\.avsc$//' | sed 's/-value-operation\.avsc$//')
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
        echo "      Tópicos configurados:"
        python3 -c "
import json
import sys
import os

appsettings_path = sys.argv[1]
if os.path.exists(appsettings_path):
    try:
        with open(appsettings_path, 'r', encoding='utf-8') as f:
            config = json.load(f)
        
        if 'Kafka' in config and 'Producers' in config['Kafka']:
            for bean_name, bean_config in config['Kafka']['Producers'].items():
                topic = bean_config.get('Topic', 'N/A')
                print(f'         - {topic} (Bean: {bean_name})')
    except Exception as e:
        pass
" "$PROJECT_ROOT/appsettings.json" 2>/dev/null || echo "      ⚠️  No se pudo leer appsettings.json"
    fi
    echo ""
fi
echo ""
echo "📋 Para usar los paquetes en tus proyectos .NET:"
echo "   1. Agrega el feed local a tu proyecto (si no está en NuGet.Config global):"
echo "      dotnet nuget add source $NUGET_FEED_DIR --name local-feed"
echo ""
echo "   2. Agrega el paquete a tu proyecto:"
echo "      dotnet add package Gs.Ftt.Library.Producer.sergio.prueba --version 0.0.1 --source local-feed"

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
echo "   dotnet add package Gs.Ftt.Library.Producer.sergio.prueba --version 0.0.1 --source local-feed"

echo ""
echo "3️⃣  O edita tu .csproj manualmente:"
echo "   <PackageReference Include="NOMBRE_DEL_PAQUETE" Version="VERSION" />"
echo ""
echo "4️⃣  Verifica la instalación:"
echo "   dotnet list package"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📚 Para más información, consulta: GUIA_INSTALACION_DOTNET.md"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
