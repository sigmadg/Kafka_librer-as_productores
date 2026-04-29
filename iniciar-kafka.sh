#!/bin/bash
# Script para iniciar Kafka usando Docker Compose

cd "$(dirname "$0")"

echo "=========================================="
echo "INICIANDO KAFKA CON DOCKER COMPOSE"
echo "=========================================="
echo ""

# Verificar si Docker está instalado
if ! command -v docker &> /dev/null; then
    echo "❌ ERROR: Docker no está instalado"
    echo "Por favor instala Docker primero:"
    echo "  https://docs.docker.com/get-docker/"
    exit 1
fi

# Verificar si Docker Compose está instalado
if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "❌ ERROR: Docker Compose no está instalado"
    echo "Por favor instala Docker Compose primero"
    exit 1
fi

# Verificar si Kafka ya está ejecutándose
if docker ps | grep -q kafka; then
    echo "⚠️  Kafka ya está ejecutándose"
    echo "Para detenerlo: docker-compose down"
    echo ""
    read -p "¿Deseas reiniciarlo? (s/n): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Ss]$ ]]; then
        echo "Deteniendo Kafka existente..."
        docker-compose down 2>/dev/null || docker compose down 2>/dev/null
    else
        echo "Kafka ya está ejecutándose. Continuando..."
        exit 0
    fi
fi

echo "Iniciando Zookeeper y Kafka..."
echo ""

# Intentar con docker-compose primero, luego con docker compose
if command -v docker-compose &> /dev/null; then
    docker-compose up -d
else
    docker compose up -d
fi

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Kafka iniciado correctamente"
    echo ""
    echo "Kafka está disponible en:"
    echo "  - localhost:9092"
    echo ""
    echo "Para ver los logs:"
    echo "  docker-compose logs -f kafka"
    echo ""
    echo "Para detener Kafka:"
    echo "  docker-compose down"
    echo ""
    echo "Esperando a que Kafka esté listo..."
    sleep 5
    
    # Verificar que Kafka esté respondiendo
    echo "Verificando conexión a Kafka..."
    timeout 30 bash -c 'until nc -z localhost 9092; do sleep 1; done' && \
        echo "✅ Kafka está listo y respondiendo" || \
        echo "⚠️  Kafka puede estar aún iniciando. Espera unos segundos más."
else
    echo ""
    echo "❌ Error al iniciar Kafka"
    echo "Verifica los logs con: docker-compose logs"
    exit 1
fi

