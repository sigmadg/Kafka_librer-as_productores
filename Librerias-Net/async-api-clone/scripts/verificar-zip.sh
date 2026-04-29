#!/bin/bash

# Script para verificar el contenido de un ZIP generado

set -e

ZIP_FILE="${1:-async-api-clone/output/installer-sergio-prueba.zip}"

if [ ! -f "$ZIP_FILE" ]; then
    echo "❌ Error: No se encontró el archivo ZIP: $ZIP_FILE"
    echo ""
    echo "Uso: $0 [ruta-al-zip]"
    echo "Ejemplo: $0 async-api-clone/output/installer-sergio-prueba.zip"
    exit 1
fi

echo "=========================================="
echo "Verificando contenido del ZIP"
echo "=========================================="
echo "📦 Archivo: $ZIP_FILE"
echo ""

# Verificar tamaño del ZIP
ZIP_SIZE=$(du -h "$ZIP_FILE" | cut -f1)
echo "📊 Tamaño del ZIP: $ZIP_SIZE"
echo ""

# Listar contenido
echo "📁 Contenido del ZIP:"
echo "----------------------------------------"
unzip -l "$ZIP_FILE" 2>/dev/null | tail -n +4 | head -n -2
echo ""

# Verificar componentes específicos
echo "🔍 Verificando componentes:"
echo "----------------------------------------"

# Verificar paquetes NuGet
NUPKG_COUNT=$(unzip -l "$ZIP_FILE" 2>/dev/null | grep -c "\.nupkg" || echo "0")
echo "📦 Paquetes NuGet (.nupkg): $NUPKG_COUNT"
if [ "$NUPKG_COUNT" -eq 0 ]; then
    echo "   ⚠️  No se encontraron paquetes NuGet"
fi

# Verificar install.sh
if unzip -l "$ZIP_FILE" 2>/dev/null | grep -q "install.sh"; then
    echo "✅ install.sh: Presente"
else
    echo "❌ install.sh: FALTANTE"
fi

# Verificar README.md
if unzip -l "$ZIP_FILE" 2>/dev/null | grep -q "README.md"; then
    echo "✅ README.md: Presente"
else
    echo "⚠️  README.md: No encontrado (opcional)"
fi

# Verificar appsettings.json
if unzip -l "$ZIP_FILE" 2>/dev/null | grep -q "appsettings.json"; then
    echo "✅ appsettings.json: Presente"
else
    echo "⚠️  appsettings.json: No encontrado (opcional)"
fi

# Verificar esquemas Avro
SCHEMA_COUNT=$(unzip -l "$ZIP_FILE" 2>/dev/null | grep -c "schemas/.*\.avsc" || echo "0")
echo "📄 Esquemas Avro (.avsc): $SCHEMA_COUNT"
if [ "$SCHEMA_COUNT" -eq 0 ]; then
    echo "   ⚠️  No se encontraron esquemas Avro"
fi

# Verificar archivos fuente C#
SRC_CS_COUNT=$(unzip -l "$ZIP_FILE" 2>/dev/null | grep -c "src/.*\.cs" || echo "0")
echo "📝 Archivos fuente C# (src/): $SRC_CS_COUNT"
if [ "$SRC_CS_COUNT" -eq 0 ]; then
    echo "   ⚠️  No se encontraron archivos fuente C# en src/"
fi

# Verificar carpeta library/
LIBRARY_COUNT=$(unzip -l "$ZIP_FILE" 2>/dev/null | grep -c "^.*library/" || echo "0")
echo "📁 Archivos en library/: $LIBRARY_COUNT"
if [ "$LIBRARY_COUNT" -eq 0 ]; then
    echo "   ❌ CARPETA LIBRARY FALTANTE - Este es el problema principal"
    echo "   💡 La carpeta completa de la librería debería estar en library/"
else
    echo "   ✅ Carpeta library/ presente con $LIBRARY_COUNT archivo(s)"
    
    # Mostrar estructura de library/
    echo ""
    echo "   📂 Estructura de library/:"
    unzip -l "$ZIP_FILE" 2>/dev/null | grep "^.*library/" | head -20 | sed 's/^/      /'
    if [ "$LIBRARY_COUNT" -gt 20 ]; then
        echo "      ... y $((LIBRARY_COUNT - 20)) archivo(s) más"
    fi
fi

echo ""
echo "=========================================="
echo "Resumen"
echo "=========================================="

if [ "$NUPKG_COUNT" -gt 0 ] && [ "$LIBRARY_COUNT" -gt 0 ]; then
    echo "✅ ZIP completo: Contiene paquetes NuGet y carpeta library/"
elif [ "$NUPKG_COUNT" -gt 0 ]; then
    echo "⚠️  ZIP incompleto: Tiene paquetes NuGet pero falta la carpeta library/"
    echo "   💡 Esto puede deberse a que la librería no se encontró en el directorio output"
elif [ "$LIBRARY_COUNT" -gt 0 ]; then
    echo "⚠️  ZIP incompleto: Tiene carpeta library/ pero faltan paquetes NuGet"
else
    echo "❌ ZIP muy incompleto: Faltan componentes esenciales"
fi

echo ""
echo "💡 Para ver el contenido completo:"
echo "   unzip -l $ZIP_FILE"

