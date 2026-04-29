#!/bin/bash

# Script para ejecutar el consumer de Kafka

echo "=========================================="
echo "Ejecutando Consumer para TP-SERGIO-PRUEBA-V1-COMPRAS-ADD"
echo "=========================================="
echo ""

# Verificar que dotnet esté instalado
if ! command -v dotnet &> /dev/null; then
    echo "❌ Error: .NET SDK no está instalado"
    exit 1
fi

# Ejecutar el consumer
dotnet run

