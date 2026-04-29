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

# Crear una red Docker específica para Kafka y Zookeeper si no existe
NETWORK_NAME="kafka-network"
if ! docker network inspect "$NETWORK_NAME" >/dev/null 2>&1; then
    echo ""
    echo "🔧 Creando red Docker: $NETWORK_NAME..."
    docker network create $NETWORK_NAME
    if [ $? -eq 0 ]; then
        echo "✅ Red creada"
    else
        echo "❌ Error al crear la red"
        exit 1
    fi
else
    echo ""
    echo "🔗 Usando red existente: $NETWORK_NAME"
fi

# Verificar si Zookeeper está corriendo
if ! docker ps | grep -q "zookeeper"; then
    echo ""
    echo "⚠️  Zookeeper no está corriendo. Kafka necesita Zookeeper."
    echo "   Iniciando Zookeeper primero..."
    echo ""
    
    # Eliminar Zookeeper viejo si existe
    docker rm -f zookeeper 2>/dev/null
    
    # Iniciar Zookeeper en la red específica
    docker run -d \
        --name zookeeper \
        --network $NETWORK_NAME \
        -p 2181:2181 \
        -e ZOOKEEPER_CLIENT_PORT=2181 \
        -e ZOOKEEPER_TICK_TIME=2000 \
        confluentinc/cp-zookeeper:7.5.0
    
    if [ $? -eq 0 ]; then
        echo "✅ Zookeeper iniciado"
        echo "⏳ Esperando a que Zookeeper esté listo..."
        sleep 5
    else
        echo "❌ Error al iniciar Zookeeper"
        exit 1
    fi
else
    # Verificar que Zookeeper esté en la red correcta
    # Usar docker network ls para verificar si zookeeper está en la red correcta
    ZOOKEEPER_IN_NETWORK=$(docker network inspect "$NETWORK_NAME" 2>/dev/null | grep -q "zookeeper" && echo "yes" || echo "no")
    if [ "$ZOOKEEPER_IN_NETWORK" != "yes" ]; then
        echo ""
        echo "⚠️  Zookeeper está en otra red o sin red. Reiniciando en la red correcta..."
        docker stop zookeeper 2>/dev/null
        docker rm zookeeper 2>/dev/null
        docker run -d \
            --name zookeeper \
            --network $NETWORK_NAME \
            -p 2181:2181 \
            -e ZOOKEEPER_CLIENT_PORT=2181 \
            -e ZOOKEEPER_TICK_TIME=2000 \
            confluentinc/cp-zookeeper:7.5.0
        if [ $? -eq 0 ]; then
            echo "✅ Zookeeper reiniciado en la red correcta"
            sleep 5
        else
            echo "❌ Error al reiniciar Zookeeper"
            exit 1
        fi
    else
        echo ""
        echo "✅ Zookeeper ya está en la red correcta"
    fi
fi

ZOOKEEPER_HOST="zookeeper"

# Verificar si Zookeeper está corriendo
if ! docker ps | grep -q "zookeeper"; then
    echo ""
    echo "❌ Zookeeper no está corriendo. Por favor inicia Zookeeper primero."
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
    -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=PLAINTEXT:PLAINTEXT \
    -e KAFKA_INTER_BROKER_LISTENER_NAME=PLAINTEXT \
    -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
    -e KAFKA_AUTO_CREATE_TOPICS_ENABLE=true \
    confluentinc/cp-kafka:7.5.0

if [ $? -eq 0 ]; then
    echo ""
    echo "⏳ Esperando a que Kafka esté completamente listo..."
    
    # Esperar hasta que Kafka esté listo (máximo 30 segundos)
    MAX_WAIT=30
    WAIT_COUNT=0
    while [ $WAIT_COUNT -lt $MAX_WAIT ]; do
        if docker logs kafka 2>&1 | grep -q "started (kafka.server.KafkaServer)"; then
            echo "✅ Kafka está listo"
            break
        fi
        sleep 1
        WAIT_COUNT=$((WAIT_COUNT + 1))
        echo -n "."
    done
    echo ""
    
    if [ $WAIT_COUNT -ge $MAX_WAIT ]; then
        echo "⚠️  Kafka puede no estar completamente listo. Revisa los logs con: docker logs kafka"
    fi
    
    echo ""
    echo "📊 Estado de los contenedores:"
    docker ps | grep -E "kafka|zookeeper"
    echo ""
    echo "=========================================="
    echo "✅ Kafka está listo en localhost:9092"
    echo "=========================================="
    echo ""
    echo "💡 Para ver los logs de Kafka: docker logs -f kafka"
    echo "💡 Para ver los logs de Zookeeper: docker logs -f zookeeper"
else
    echo ""
    echo "❌ Error al iniciar Kafka"
    echo "💡 Revisa los logs con: docker logs kafka"
    exit 1
fi

