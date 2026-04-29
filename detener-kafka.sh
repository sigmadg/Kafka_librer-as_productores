#!/bin/bash
# Script para detener Kafka

cd "$(dirname "$0")"

echo "Deteniendo Kafka y Zookeeper..."

if command -v docker-compose &> /dev/null; then
    docker-compose down
else
    docker compose down
fi

if [ $? -eq 0 ]; then
    echo "✅ Kafka detenido correctamente"
else
    echo "⚠️  Error al detener Kafka (puede que no esté ejecutándose)"
fi

