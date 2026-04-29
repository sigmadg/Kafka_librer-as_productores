#!/bin/bash
# Script para iniciar Kafka y Zookeeper localmente

export KAFKA_HOME=~/kafka/kafka_2.13-4.1.1
export PATH=$PATH:$KAFKA_HOME/bin

echo "=========================================="
echo "  Iniciando Kafka y Zookeeper"
echo "=========================================="
echo ""

# Verificar que Kafka está instalado
if [ ! -d "$KAFKA_HOME" ]; then
    echo "❌ Error: Kafka no está instalado en $KAFKA_HOME"
    echo "   Ejecuta primero: ./instalar_kafka.sh"
    exit 1
fi

# Verificar si ya están corriendo
ZOOKEEPER_PID=$(ps aux | grep zookeeper-server-start | grep -v grep | awk '{print $2}')
KAFKA_PID=$(ps aux | grep kafka-server-start | grep -v grep | awk '{print $2}')

if [ -n "$ZOOKEEPER_PID" ]; then
    echo "⚠️  Zookeeper ya está corriendo (PID: $ZOOKEEPER_PID)"
else
    echo "🚀 Iniciando Zookeeper..."
    cd $KAFKA_HOME
    nohup bin/zookeeper-server-start.sh config/zookeeper.properties > /tmp/zookeeper.log 2>&1 &
    ZOOKEEPER_PID=$!
    echo "   Zookeeper iniciado (PID: $ZOOKEEPER_PID)"
    echo "   Logs en: /tmp/zookeeper.log"
    sleep 5
fi

if [ -n "$KAFKA_PID" ]; then
    echo "⚠️  Kafka ya está corriendo (PID: $KAFKA_PID)"
else
    echo "🚀 Iniciando Kafka..."
    cd $KAFKA_HOME
    nohup bin/kafka-server-start.sh config/server.properties > /tmp/kafka.log 2>&1 &
    KAFKA_PID=$!
    echo "   Kafka iniciado (PID: $KAFKA_PID)"
    echo "   Logs en: /tmp/kafka.log"
    sleep 8
fi

echo ""
echo "✅ Kafka y Zookeeper están corriendo"
echo ""
echo "📋 Procesos:"
ps aux | grep -E "zookeeper|kafka" | grep -v grep | awk '{print "   PID", $2, "-", $11, $12, $13}'
echo ""
echo "🔍 Verificar estado:"
echo "   tail -f /tmp/zookeeper.log"
echo "   tail -f /tmp/kafka.log"
echo ""
echo "📝 Comandos útiles:"
echo "   Listar topics: $KAFKA_HOME/bin/kafka-topics.sh --list --bootstrap-server localhost:9092"
echo "   Crear topic: $KAFKA_HOME/bin/kafka-topics.sh --create --topic test --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1"
echo ""
echo "🛑 Para detener:"
echo "   ./detener_kafka.sh"
echo ""

