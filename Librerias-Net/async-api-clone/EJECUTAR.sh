#!/bin/bash

# Script rápido para ejecutar el servicio (asume que ya está instalado)

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VENV_DIR="$PROJECT_DIR/venv"

echo "=========================================="
echo "EJECUTANDO async-api"
echo "=========================================="
echo ""

# Verificar si existe el entorno virtual
if [ ! -d "$VENV_DIR" ]; then
    echo "❌ Entorno virtual no encontrado."
    echo "   Por favor ejecuta primero: ./INSTALAR_Y_EJECUTAR.sh"
    exit 1
fi

# Activar entorno virtual
echo "🔧 Activando entorno virtual..."
source "$VENV_DIR/bin/activate"

# Cambiar al directorio del proyecto
cd "$PROJECT_DIR"

# Verificar que app.py existe
if [ ! -f "app.py" ]; then
    echo "❌ Archivo app.py no encontrado"
    exit 1
fi

# Configurar PYTHONPATH para incluir el directorio actual
export PYTHONPATH="$PROJECT_DIR:$PYTHONPATH"

# Verificar que library_config_vault existe
if [ -d "$PROJECT_DIR/libs" ] && [ -f "$PROJECT_DIR/libs/library_config_vault-0.0.0-py3-none-any.whl" ]; then
    echo "✓ library_config_vault encontrado en libs/"
    # Instalar si no está instalado
    pip install -q "$PROJECT_DIR/libs/library_config_vault-0.0.0-py3-none-any.whl" 2>/dev/null || true
elif python -c "import library_config_vault" 2>/dev/null; then
    echo "✓ library_config_vault está instalado"
else
    echo "⚠️  library_config_vault no encontrado"
    echo "   El servicio puede no funcionar correctamente"
    echo "   Intenta instalarlo desde libs/library_config_vault-0.0.0-py3-none-any.whl"
fi

# Verificar herramientas opcionales para proyectos .NET
if command -v dotnet &> /dev/null; then
    DOTNET_VERSION=$(dotnet --version 2>/dev/null || echo "desconocida")
    echo "✓ .NET SDK encontrado (versión: $DOTNET_VERSION)"
    echo "   Los proyectos .NET generados podrán compilarse y empaquetarse"
else
    echo "⚠️  .NET SDK no encontrado"
    echo "   Los proyectos .NET se generarán pero no se compilarán automáticamente"
    echo "   Instala .NET SDK desde: https://dotnet.microsoft.com/download"
fi

# Verificar herramientas opcionales para proyectos Java (legacy)
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn --version 2>/dev/null | head -n 1 || echo "desconocida")
    echo "✓ Maven encontrado ($MVN_VERSION)"
    echo "   Los proyectos Java (legacy) podrán compilarse"
else
    echo "ℹ️  Maven no encontrado (solo necesario para proyectos Java legacy)"
fi

echo "✅ Entorno listo"
echo ""
echo "🚀 Iniciando servidor Flask..."
echo "   URL: http://localhost:9090"
echo "   Health: http://localhost:9090/ftt/specs-generator/v1/health"
echo "   Async-API: http://localhost:9090/ftt/specs-generator/v1/async-apis"
echo ""
echo "   Presiona Ctrl+C para detener"
echo ""
echo "=========================================="
echo ""

# Ejecutar la aplicación
python app.py

