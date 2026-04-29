"""Generadores de scripts bash para proyectos .NET"""


def generate_build_scripts():
    """Genera scripts útiles para la carpeta build/"""
    scripts = {}
    
    # build.sh - Script principal de compilación
    # [C] SCRIPTS BUILD/RUN - Detección correcta de PROJECT_ROOT
    # FIX-C: Detección robusta de PROJECT_ROOT desde cualquier directorio
    scripts['build.sh'] = '''#!/bin/bash
# Script de compilación del proyecto .NET
# Generado automáticamente por async-api-clone

set -e

# [C] Detectar PROJECT_ROOT desde cualquier directorio
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

# Cambiar al directorio raíz del proyecto
cd "$PROJECT_ROOT"

echo "🔨 Compilando proyecto .NET..."
echo "   📍 Directorio del proyecto: $PROJECT_ROOT"
echo ""

# Ejecutar pre-build si existe
if [ -f "$SCRIPT_DIR/pre-build.sh" ]; then
    echo "📋 Ejecutando pre-build.sh..."
    bash "$SCRIPT_DIR/pre-build.sh"
    echo ""
fi

# Compilar el proyecto
echo "🔨 Compilando con dotnet build..."
dotnet build

# Verificar resultado
if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Compilación exitosa!"
    
    # Ejecutar post-build si existe
    if [ -f "$SCRIPT_DIR/post-build.sh" ]; then
        echo ""
        echo "📋 Ejecutando post-build.sh..."
        bash "$SCRIPT_DIR/post-build.sh"
    fi
else
    echo ""
    echo "❌ Error en la compilación"
    exit 1
fi
'''
    
    # pre-build.sh - Script ejecutado antes de compilar
    scripts['pre-build.sh'] = '''#!/bin/bash
# Script pre-compilación
# Este script se ejecuta ANTES de compilar el proyecto
# Puedes personalizarlo según tus necesidades

set -e

echo "🔧 Ejecutando tareas pre-compilación..."

# Ejemplo: Limpiar archivos temporales
# echo "🧹 Limpiando archivos temporales..."
# rm -rf obj/ bin/

# Ejemplo: Restaurar paquetes NuGet
# echo "📦 Restaurando paquetes NuGet..."
# dotnet restore

# Ejemplo: Verificar dependencias
# echo "🔍 Verificando dependencias..."
# dotnet list package

echo "✅ Pre-compilación completada"
'''
    
    # post-build.sh - Script ejecutado después de compilar
    scripts['post-build.sh'] = '''#!/bin/bash
# Script post-compilación
# Este script se ejecuta DESPUÉS de compilar el proyecto
# Puedes personalizarlo según tus necesidades

set -e

echo "🔧 Ejecutando tareas post-compilación..."

# Ejemplo: Copiar archivos adicionales
# echo "📋 Copiando archivos adicionales..."
# cp -r schemas/ bin/Debug/net8.0/

# Ejemplo: Ejecutar tests
# echo "🧪 Ejecutando tests..."
# dotnet test

# Ejemplo: Generar documentación
# echo "📚 Generando documentación..."
# dotnet doc

echo "✅ Post-compilación completada"
'''
    
    return scripts


def generate_run_scripts():
    """Genera scripts útiles para la carpeta run/"""
    scripts = {}
    
    # run.sh - Script para ejecutar en modo desarrollo
    # [C] SCRIPTS BUILD/RUN - Detección correcta de PROJECT_ROOT
    # [D] PUERTO 8090 OCUPADO - Chequeo de puerto antes de iniciar
    # FIX-C: Detección robusta de PROJECT_ROOT desde cualquier directorio
    # FIX-D: Verificación de puerto ocupado con diagnóstico y opciones
    scripts['run.sh'] = '''#!/bin/bash
# Script para ejecutar el proyecto en modo desarrollo
# Generado automáticamente por async-api-clone

set -e

# [C] Detectar PROJECT_ROOT desde cualquier directorio
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

# Cambiar al directorio raíz del proyecto
cd "$PROJECT_ROOT"

# [D] PUERTO 8090 OCUPADO - Configurar puerto y verificar disponibilidad
PORT=${PORT:-8090}
ASPNETCORE_URLS="http://127.0.0.1:${PORT}"

echo "🚀 Iniciando aplicación .NET en modo desarrollo..."
echo "   📍 Directorio del proyecto: $PROJECT_ROOT"
echo "   🌐 Puerto configurado: $PORT"
echo ""

# [D] Verificar si el puerto está ocupado
if command -v lsof &> /dev/null || command -v netstat &> /dev/null || command -v ss &> /dev/null; then
    PORT_IN_USE=0
    PORT_PID=""
    
    # Intentar con lsof (Linux/macOS)
    if command -v lsof &> /dev/null; then
        PORT_INFO=$(lsof -ti :$PORT 2>/dev/null || echo "")
        if [ -n "$PORT_INFO" ]; then
            PORT_IN_USE=1
            PORT_PID=$(echo "$PORT_INFO" | head -1)
        fi
    # Intentar con ss (Linux)
    elif command -v ss &> /dev/null; then
        PORT_INFO=$(ss -tlnp 2>/dev/null | grep ":$PORT " || echo "")
        if [ -n "$PORT_INFO" ]; then
            PORT_IN_USE=1
            PORT_PID=$(echo "$PORT_INFO" | grep -oP 'pid=\K[0-9]+' | head -1 || echo "")
        fi
    # Intentar con netstat (fallback)
    elif command -v netstat &> /dev/null; then
        PORT_INFO=$(netstat -tlnp 2>/dev/null | grep ":$PORT " || echo "")
        if [ -n "$PORT_INFO" ]; then
            PORT_IN_USE=1
            PORT_PID=$(echo "$PORT_INFO" | grep -oP '[0-9]+/[^ ]+' | head -1 | cut -d'/' -f1 || echo "")
        fi
    fi
    
    if [ "$PORT_IN_USE" = "1" ]; then
        echo "⚠️  El puerto $PORT está ocupado"
        if [ -n "$PORT_PID" ]; then
            PID_FILE="$PROJECT_ROOT/.run/app.pid"
            # Verificar si el proceso es de este proyecto
            if [ -f "$PID_FILE" ] && [ "$PORT_PID" = "$(cat "$PID_FILE" 2>/dev/null)" ]; then
                echo "   ℹ️  El proceso que ocupa el puerto es de este proyecto (PID: $PORT_PID)"
                echo "   💡 Ejecuta './stop.sh' para detener la instancia anterior"
            else
                # Mostrar información del proceso
                echo "   📋 Proceso que ocupa el puerto:"
                if command -v ps &> /dev/null && [ -n "$PORT_PID" ]; then
                    ps -p "$PORT_PID" -o pid,cmd --no-headers 2>/dev/null || echo "      PID: $PORT_PID (no se pudo obtener más información)"
                fi
            fi
            echo ""
            echo "   💡 Opciones:"
            echo "      1. Detener el proceso manualmente: kill $PORT_PID"
            echo "      2. Cambiar el puerto: PORT=8091 ./run.sh"
            echo "      3. Cambiar en appsettings.json o variable de entorno ASPNETCORE_URLS"
            exit 1
        fi
    fi
fi

# Verificar que el proyecto compila antes de ejecutar
if ! dotnet build --no-restore > /dev/null 2>&1; then
    echo "❌ Error: El proyecto no compila. Ejecuta './build/build.sh' primero."
    exit 1
fi

# Ejecutar el proyecto con el puerto configurado
echo "▶️  Ejecutando: dotnet run"
echo ""
env ASPNETCORE_URLS="$ASPNETCORE_URLS" dotnet run
'''
    
    # start.sh - Script para iniciar el servicio
    # [C] SCRIPTS BUILD/RUN - Detección correcta de PROJECT_ROOT
    # [D] PUERTO 8090 OCUPADO - Chequeo de puerto antes de iniciar
    # [F] MENSAJES CORRECTOS - Rutas correctas en mensajes
    # FIX-C: Detección robusta de PROJECT_ROOT desde cualquier directorio
    # FIX-D: Verificación de puerto ocupado con diagnóstico y opciones
    # FIX-F: Mensajes corregidos con rutas relativas correctas
    scripts['start.sh'] = '''#!/bin/bash
# Script para iniciar el servicio/aplicación
# Generado automáticamente por async-api-clone

set -e

# [C] Detectar PROJECT_ROOT desde cualquier directorio
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

# Cambiar al directorio raíz del proyecto
cd "$PROJECT_ROOT"

# [C] Rutas consistentes desde PROJECT_ROOT
PID_FILE="$PROJECT_ROOT/.run/app.pid"
LOG_FILE="$PROJECT_ROOT/.run/app.log"
RUN_DIR="$PROJECT_ROOT/.run"

# Crear directorio .run si no existe
mkdir -p "$RUN_DIR"

# [D] PUERTO 8090 OCUPADO - Configurar puerto y verificar disponibilidad
PORT=${PORT:-8090}
ASPNETCORE_URLS="http://127.0.0.1:${PORT}"

echo "🚀 Iniciando aplicación .NET..."
echo "   📍 Directorio del proyecto: $PROJECT_ROOT"
echo "   🌐 Puerto configurado: $PORT"
echo ""

# [D] Verificar si el puerto está ocupado
if command -v lsof &> /dev/null || command -v netstat &> /dev/null || command -v ss &> /dev/null; then
    PORT_IN_USE=0
    PORT_PID=""
    
    # Intentar con lsof (Linux/macOS)
    if command -v lsof &> /dev/null; then
        PORT_INFO=$(lsof -ti :$PORT 2>/dev/null || echo "")
        if [ -n "$PORT_INFO" ]; then
            PORT_IN_USE=1
            PORT_PID=$(echo "$PORT_INFO" | head -1)
        fi
    # Intentar con ss (Linux)
    elif command -v ss &> /dev/null; then
        PORT_INFO=$(ss -tlnp 2>/dev/null | grep ":$PORT " || echo "")
        if [ -n "$PORT_INFO" ]; then
            PORT_IN_USE=1
            PORT_PID=$(echo "$PORT_INFO" | grep -oP 'pid=\K[0-9]+' | head -1 || echo "")
        fi
    # Intentar con netstat (fallback)
    elif command -v netstat &> /dev/null; then
        PORT_INFO=$(netstat -tlnp 2>/dev/null | grep ":$PORT " || echo "")
        if [ -n "$PORT_INFO" ]; then
            PORT_IN_USE=1
            PORT_PID=$(echo "$PORT_INFO" | grep -oP '[0-9]+/[^ ]+' | head -1 | cut -d'/' -f1 || echo "")
        fi
    fi
    
    if [ "$PORT_IN_USE" = "1" ]; then
        echo "⚠️  El puerto $PORT está ocupado"
        if [ -n "$PORT_PID" ]; then
            # Verificar si el proceso es de este proyecto
            if [ -f "$PID_FILE" ] && [ "$PORT_PID" = "$(cat "$PID_FILE" 2>/dev/null)" ]; then
                echo "   ℹ️  El proceso que ocupa el puerto es de este proyecto (PID: $PORT_PID)"
                echo "   💡 Ejecuta './stop.sh' para detener la instancia anterior"
                exit 1
            else
                # Mostrar información del proceso
                echo "   📋 Proceso que ocupa el puerto:"
                if command -v ps &> /dev/null && [ -n "$PORT_PID" ]; then
                    ps -p "$PORT_PID" -o pid,cmd --no-headers 2>/dev/null || echo "      PID: $PORT_PID (no se pudo obtener más información)"
                fi
                echo ""
                echo "   💡 Opciones:"
                echo "      1. Detener el proceso manualmente: kill $PORT_PID"
                echo "      2. Cambiar el puerto: PORT=8091 ./start.sh"
                echo "      3. Cambiar en appsettings.json o variable de entorno ASPNETCORE_URLS"
                exit 1
            fi
        fi
    fi
fi

# Verificar si ya está corriendo (por PID_FILE)
if [ -f "$PID_FILE" ]; then
    OLD_PID=$(cat "$PID_FILE" 2>/dev/null || echo "")
    if [ -n "$OLD_PID" ] && ps -p "$OLD_PID" > /dev/null 2>&1; then
        echo "⚠️  La aplicación ya está corriendo (PID: $OLD_PID)"
        echo "   [F] Usa './stop.sh' para detenerla primero"
        exit 1
    else
        # El archivo existe pero el proceso no, limpiar
        rm -f "$PID_FILE"
    fi
fi

# Verificar que el proyecto compila
if ! dotnet build --no-restore > /dev/null 2>&1; then
    echo "❌ Error: El proyecto no compila. Ejecuta './build/build.sh' primero."
    exit 1
fi

# Ejecutar en background y guardar el PID
echo "▶️  Iniciando aplicación en background..."
nohup env ASPNETCORE_URLS="$ASPNETCORE_URLS" dotnet run > "$LOG_FILE" 2>&1 &
APP_PID=$!
echo $APP_PID > "$PID_FILE"

echo "✅ Aplicación iniciada (PID: $APP_PID)"
echo "📋 Logs disponibles en: $LOG_FILE"
echo "🌐 URL: http://127.0.0.1:$PORT"
echo ""
echo "   [F] Para detener la aplicación, ejecuta: ./stop.sh"
'''
    
    # stop.sh - Script para detener el servicio
    # [C] SCRIPTS BUILD/RUN - Detección correcta de PROJECT_ROOT
    scripts['stop.sh'] = '''#!/bin/bash
# Script para detener el servicio/aplicación
# Generado automáticamente por async-api-clone

set -e

# [C] Detectar PROJECT_ROOT desde cualquier directorio
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

# [C] Rutas consistentes desde PROJECT_ROOT
PID_FILE="$PROJECT_ROOT/.run/app.pid"

if [ ! -f "$PID_FILE" ]; then
    echo "ℹ️  No hay aplicación corriendo (no se encontró $PID_FILE)"
    exit 0
fi

APP_PID=$(cat "$PID_FILE" 2>/dev/null || echo "")

if [ -z "$APP_PID" ] || ! ps -p "$APP_PID" > /dev/null 2>&1; then
    echo "ℹ️  La aplicación no está corriendo (PID: ${APP_PID:-N/A} no existe)"
    rm -f "$PID_FILE"
    exit 0
fi

echo "🛑 Deteniendo aplicación (PID: $APP_PID)..."

# Intentar terminar de forma suave
kill "$APP_PID" 2>/dev/null || true

# Esperar un poco
sleep 2

# Si aún está corriendo, forzar terminación
if ps -p "$APP_PID" > /dev/null 2>&1; then
    echo "⚠️  La aplicación no se detuvo, forzando terminación..."
    kill -9 "$APP_PID" 2>/dev/null || true
    sleep 1
fi

# Verificar que se detuvo
if ps -p "$APP_PID" > /dev/null 2>&1; then
    echo "❌ Error: No se pudo detener la aplicación"
    exit 1
else
    echo "✅ Aplicación detenida"
    rm -f "$PID_FILE"
fi
'''
    
    return scripts

