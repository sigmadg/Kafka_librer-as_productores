#!/bin/bash

# Script para detener Kafka y Zookeeper usando Docker

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_DIR"

echo "=========================================="
echo "🛑 Deteniendo Kafka y Zookeeper"
echo "=========================================="
echo ""

# Función para usar docker-compose o docker compose
if docker compose version &> /dev/null 2>&1; then
    DOCKER_COMPOSE="docker compose"
    USE_COMPOSE=true
elif command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE="docker-compose"
    USE_COMPOSE=true
else
    USE_COMPOSE=false
fi

# Detener contenedores
echo "Deteniendo contenedores..."
if [ "$USE_COMPOSE" = true ]; then
    $DOCKER_COMPOSE down
else
    echo "   Deteniendo Kafka..."
    docker stop kafka 2>/dev/null || true
    echo "   Deteniendo Zookeeper..."
    docker stop zookeeper 2>/dev/null || true
fi

echo ""
echo "✅ Kafka y Zookeeper detenidos"
echo ""

