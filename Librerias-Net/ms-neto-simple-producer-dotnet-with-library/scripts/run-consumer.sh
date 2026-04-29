#!/bin/bash

# Script para ejecutar el consumer de Kafka

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
CONSUMER_DIR="$PROJECT_DIR/kafka-consumer"

cd "$CONSUMER_DIR"

echo "=========================================="
echo "Ejecutando Kafka Consumer"
echo "=========================================="
echo ""
echo "El tópico se obtendrá automáticamente del appsettings.json"
echo "Bootstrap Servers: localhost:9092"
echo ""
echo "Presiona Ctrl+C para detener el consumer"
echo ""

# Usar el dotnet de ~/.dotnet que tiene .NET 8.0
~/.dotnet/dotnet run

