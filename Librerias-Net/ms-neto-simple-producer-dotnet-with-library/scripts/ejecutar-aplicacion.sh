#!/bin/bash

# Script para ejecutar la aplicación correctamente

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_DIR"

echo "=========================================="
echo "🚀 Ejecutando ms-neto-simple-producer-dotnet"
echo "=========================================="
echo ""

# 1. Verificar que estamos en el directorio correcto
if [ ! -f "ms-neto-simple-producer-dotnet.csproj" ]; then
    echo "❌ Error: No se encontró ms-neto-simple-producer-dotnet.csproj"
    echo "   Estás en: $(pwd)"
    echo "   Debes estar en el directorio del proyecto"
    exit 1
fi

# 2. Verificar que Kafka esté corriendo
echo "1️⃣  Verificando Kafka..."
if ! docker ps | grep -q kafka; then
    echo "   ⚠️  Kafka no está corriendo. Iniciando..."
    ./scripts/start-kafka-docker.sh
    sleep 5
else
    echo "   ✅ Kafka está corriendo"
fi
echo ""

# 3. Liberar puerto 8090 si está en uso
echo "2️⃣  Liberando puerto 8090..."
lsof -ti:8090 | xargs kill -9 2>/dev/null || echo "   ✅ Puerto 8090 disponible"
echo ""

# 4. Compilar proyecto
echo "3️⃣  Compilando proyecto..."
dotnet build ms-neto-simple-producer-dotnet.csproj > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "   ✅ Compilación exitosa"
else
    echo "   ❌ Error en la compilación"
    dotnet build ms-neto-simple-producer-dotnet.csproj
    exit 1
fi
echo ""

# 5. Ejecutar aplicación
echo "4️⃣  Ejecutando aplicación..."
echo "   📍 URL: http://localhost:8090"
echo "   📍 Swagger: http://localhost:8090/swagger"
echo "   ⏹️  Presiona Ctrl+C para detener"
echo ""

dotnet run ms-neto-simple-producer-dotnet.csproj

