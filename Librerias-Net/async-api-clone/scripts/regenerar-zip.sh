#!/bin/bash

# Script para regenerar el ZIP con todos los archivos de la librería

set -e

UNIT="${1:-sergio}"
DOMAIN="${2:-prueba}"
ADAPTER_TYPE="${3:-producer}"

echo "=========================================="
echo "Regenerando ZIP para $ADAPTER_TYPE"
echo "=========================================="
echo "📦 Unidad: $UNIT"
echo "📦 Dominio: $DOMAIN"
echo ""

# Navegar al directorio de async-api-clone
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ASYNC_API_DIR="$(dirname "$SCRIPT_DIR")"
cd "$ASYNC_API_DIR"

# Verificar que existe la librería
LIBRARY_NAME="library-${ADAPTER_TYPE}-${UNIT}-${DOMAIN}"
LIBRARY_PATH="output/${LIBRARY_NAME}"

if [ ! -d "$LIBRARY_PATH" ]; then
    echo "❌ Error: No se encontró la librería en: $LIBRARY_PATH"
    exit 1
fi

echo "✅ Librería encontrada: $LIBRARY_PATH"
echo ""

# Verificar que existe ComprasAdd.cs
COMPRAS_ADD_FILE="${LIBRARY_PATH}/src/com/gs/${UNIT}/${DOMAIN}/v1/model/compras/add/ComprasAdd.cs"
if [ ! -f "$COMPRAS_ADD_FILE" ]; then
    echo "⚠️  Advertencia: No se encontró ComprasAdd.cs"
    echo "   Ruta esperada: $COMPRAS_ADD_FILE"
    echo "   💡 El archivo debería generarse automáticamente"
    echo ""
fi

# Contar archivos en la librería
TOTAL_FILES=$(find "$LIBRARY_PATH" -type f ! -path "*/bin/*" ! -path "*/obj/*" ! -name "*.pdb" ! -name "*.cache" ! -name "*.log" ! -name "*.tmp" ! -name "*.user" ! -name "*.suo" | wc -l)
echo "📊 Archivos en la librería: $TOTAL_FILES"
echo ""

# Usar Python para regenerar el ZIP
echo "🔨 Regenerando ZIP usando async-api-clone..."
echo ""

# Activar entorno virtual si existe
if [ -d "venv" ]; then
    source venv/bin/activate
fi

# Ejecutar el generador de instaladores
python3 -c "
import sys
import os
sys.path.insert(0, 'src')

from installer_tool.installer_service import generate_installers
from dto import AsyncApiType

try:
    adapter_type = AsyncApiType.PRODUCER if '${ADAPTER_TYPE}' == 'producer' else AsyncApiType.CONSUMER
    url = generate_installers(
        unit='${UNIT}',
        domain='${DOMAIN}',
        adapter_type=adapter_type,
        adapter_version='0.0.1'
    )
    print(f'✅ ZIP regenerado exitosamente')
    print(f'📦 URL: {url}')
except Exception as e:
    print(f'❌ Error al regenerar ZIP: {e}')
    import traceback
    traceback.print_exc()
    sys.exit(1)
"

echo ""
echo "=========================================="
echo "Verificando ZIP regenerado..."
echo "=========================================="

INSTALLER_NAME="installer-${UNIT}-${DOMAIN}.zip"
INSTALLER_PATH="output/${INSTALLER_NAME}"

if [ -f "$INSTALLER_PATH" ]; then
    echo "✅ ZIP encontrado: $INSTALLER_PATH"
    echo ""
    # Ejecutar script de verificación
    if [ -f "scripts/verificar-zip.sh" ]; then
        ./scripts/verificar-zip.sh "$INSTALLER_PATH"
    else
        echo "📦 Contenido del ZIP:"
        unzip -l "$INSTALLER_PATH" | head -30
    fi
else
    echo "❌ Error: No se encontró el ZIP regenerado en: $INSTALLER_PATH"
    exit 1
fi

