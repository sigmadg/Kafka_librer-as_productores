#!/bin/bash

# Script para compilar el proyecto ms-neto-simple-producer-dotnet-with-library

set -e

echo "=========================================="
echo "Compilando ms-neto-simple-producer-dotnet"
echo "=========================================="

# Navegar al directorio del proyecto
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_DIR"

echo "Directorio del proyecto: $PROJECT_DIR"

# Leer ClientId del appsettings.json
CLIENT_ID=$(grep -oP '"ClientId"\s*:\s*"\K[^"]+' appsettings.json | head -1)
if [ -z "$CLIENT_ID" ]; then
    echo "⚠️  No se encontró ClientId en appsettings.json"
    echo "   Usando configuración por defecto..."
else
    echo "📦 ClientId detectado: $CLIENT_ID"
    
    # Convertir ClientId a nombre de librería (ej: sergio-prueba -> sergio-prueba)
    LIBRARY_NAME=$(echo "$CLIENT_ID" | tr '[:upper:]' '[:lower:]' | tr ' ' '-')
    LIBRARY_DIR="../async-api-clone/output/library-producer-${LIBRARY_NAME}"
    LIBRARY_PROJECT="${LIBRARY_DIR}/LibraryProducer${LIBRARY_NAME//-/}.csproj"
    
    # Verificar si existe la librería generada
    if [ -f "$LIBRARY_PROJECT" ]; then
        echo "🔨 Compilando librería generada: library-producer-${LIBRARY_NAME}"
        cd "$LIBRARY_DIR"
        dotnet build --configuration Release
        cd "$PROJECT_DIR"
        echo "✅ Librería compilada exitosamente"
    else
        echo "⚠️  No se encontró la librería generada en: $LIBRARY_DIR"
        echo "   Asegúrate de haber generado la librería primero usando async-api-clone"
    fi
fi

# Restaurar dependencias
echo ""
echo "Restaurando dependencias..."
dotnet restore ms-neto-simple-producer-dotnet-with-library.sln

# Compilar el proyecto
echo ""
echo "Compilando proyecto..."
dotnet build ms-neto-simple-producer-dotnet-with-library.sln --configuration Release

echo ""
echo "=========================================="
echo "Compilación completada exitosamente"
echo "=========================================="

