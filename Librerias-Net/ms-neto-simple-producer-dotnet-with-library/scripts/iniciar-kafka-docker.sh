#!/bin/bash

# Script para iniciar Kafka y Zookeeper usando Docker

set -e

echo "=========================================="
echo "🚀 Iniciando Kafka y Zookeeper con Docker"
echo "=========================================="

# Verificar si los contenedores ya están corriendo
if docker ps | grep -q "zookeeper"; then
    echo "✅ Zookeeper ya está corriendo"
else
    echo "📦 Iniciando Zookeeper..."
    docker start zookeeper 2>/dev/null || docker run -d --name zookeeper -p 2181:2181 \
        -e ZOOKEEPER_CLIENT_PORT=2181 \
        -e ZOOKEEPER_TICK_TIME=2000 \
        confluentinc/cp-zookeeper:7.5.0
    echo "✅ Zookeeper iniciado"
    sleep 3
fi

if docker ps | grep -q "kafka"; then
    echo "✅ Kafka ya está corriendo"
else
    echo "📦 Iniciando Kafka..."
    docker start kafka 2>/dev/null || docker run -d --name kafka \
        -p 9092:9092 \
        -p 9101:9101 \
        --link zookeeper:zookeeper \
        -e KAFKA_BROKER_ID=1 \
        -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
        -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT \
        -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
        -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
        -e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 \
        -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 \
        -e KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS=0 \
        -e KAFKA_JMX_PORT=9101 \
        -e KAFKA_JMX_HOSTNAME=localhost \
        confluentinc/cp-kafka:7.5.0
    echo "✅ Kafka iniciado"
    sleep 5
fi

# Verificar estado
echo ""
echo "📊 Verificando estado..."
if docker ps | grep -q "kafka" && docker ps | grep -q "zookeeper"; then
    echo "✅ Kafka y Zookeeper están corriendo"
    echo ""
    echo "📋 Contenedores activos:"
    docker ps | grep -E "kafka|zookeeper"
    echo ""
    echo "🔌 Puertos:"
    echo "   - Zookeeper: 2181"
    echo "   - Kafka: 9092"
    echo "   - Kafka JMX: 9101"
else
    echo "❌ Error: Alguno de los contenedores no está corriendo"
    echo "   Revisa los logs con: docker logs kafka"
fi

echo ""
echo "=========================================="
echo "✅ Kafka listo para usar"
echo "=========================================="
echo ""
echo "Para detener Kafka y Zookeeper:"
echo "  docker stop kafka zookeeper"
echo ""
echo "Para ver los logs de Kafka:"
echo "  docker logs -f kafka"
echo ""

