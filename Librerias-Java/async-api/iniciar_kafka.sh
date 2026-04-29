#!/bin/bash
# Script para iniciar Kafka con Docker

echo "=========================================="
echo "  Iniciando Kafka con Docker"
echo "=========================================="
echo ""

# Verificar si el contenedor existe
if docker ps -a | grep -q "kafka"; then
    echo "🔍 Contenedor Kafka encontrado"
    echo ""
    echo "Opciones:"
    echo "1. Eliminar el contenedor viejo y crear uno nuevo"
    echo "2. Reiniciar el contenedor existente"
    echo ""
    read -p "Selecciona una opción (1 o 2): " opcion
    
    if [ "$opcion" = "1" ]; then
        echo ""
        echo "🗑️  Eliminando contenedor viejo..."
        docker rm -f kafka 2>/dev/null
        echo "✅ Contenedor eliminado"
        echo ""
        echo "🚀 Creando nuevo contenedor Kafka..."
    elif [ "$opcion" = "2" ]; then
        echo ""
        echo "🔄 Reiniciando contenedor existente..."
        docker start kafka
        if [ $? -eq 0 ]; then
            echo "✅ Kafka iniciado exitosamente"
            echo ""
            echo "📊 Estado del contenedor:"
            docker ps | grep kafka
            exit 0
        else
            echo "❌ Error al reiniciar. Intentando recrear..."
            docker rm -f kafka
        fi
    else
        echo "❌ Opción inválida"
        exit 1
    fi
fi

# Obtener la red de Zookeeper
ZOOKEEPER_NETWORK=$(docker inspect zookeeper 2>/dev/null | grep -A 10 "Networks" | grep -oP '"\K[^"]+_kafka-network' | head -1)

# Si no hay red específica, usar la red por defecto
if [ -z "$ZOOKEEPER_NETWORK" ]; then
    NETWORK_NAME="bridge"
    echo ""
    echo "⚠️  Zookeeper no está en una red específica. Usando red por defecto."
    
    # Verificar si Zookeeper está corriendo
    if ! docker ps | grep -q "zookeeper"; then
        echo ""
        echo "⚠️  Zookeeper no está corriendo. Kafka necesita Zookeeper."
        echo "   Iniciando Zookeeper primero..."
        echo ""
        
        # Eliminar Zookeeper viejo si existe
        docker rm -f zookeeper 2>/dev/null
        
        # Iniciar Zookeeper
        docker run -d \
            --name zookeeper \
            -p 2181:2181 \
            -e ZOOKEEPER_CLIENT_PORT=2181 \
            confluentinc/cp-zookeeper:7.5.0
        
        if [ $? -eq 0 ]; then
            echo "✅ Zookeeper iniciado"
            sleep 3
        else
            echo "❌ Error al iniciar Zookeeper"
            exit 1
        fi
    fi
    ZOOKEEPER_HOST="zookeeper"
else
    # Usar la red existente de Zookeeper
    NETWORK_NAME="$ZOOKEEPER_NETWORK"
    ZOOKEEPER_HOST="zookeeper"
    echo ""
    echo "🔗 Usando red existente: $NETWORK_NAME"
fi

# Verificar si Zookeeper está corriendo
if ! docker ps | grep -q "zookeeper"; then
    echo ""
    echo "⚠️  Zookeeper no está corriendo. Por favor inicia Zookeeper primero."
    echo "   Ejecuta: docker start zookeeper"
    exit 1
fi

# Iniciar Kafka
echo ""
echo "🚀 Iniciando Kafka en la red: $NETWORK_NAME..."
docker run -d \
    --name kafka \
    --network "$NETWORK_NAME" \
    -p 9092:9092 \
    -e KAFKA_BROKER_ID=1 \
    -e KAFKA_ZOOKEEPER_CONNECT=${ZOOKEEPER_HOST}:2181 \
    -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
    -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
    confluentinc/cp-kafka:7.5.0

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Kafka iniciado exitosamente"
    echo ""
    echo "📊 Estado de los contenedores:"
    docker ps | grep -E "kafka|zookeeper"
    echo ""
    echo "=========================================="
    echo "✅ Kafka está listo en localhost:9092"
    echo "=========================================="
else
    echo ""
    echo "❌ Error al iniciar Kafka"
    exit 1
fi

