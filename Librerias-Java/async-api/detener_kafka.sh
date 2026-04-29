#!/bin/bash
# Script para detener Kafka y Zookeeper

export KAFKA_HOME=~/kafka/kafka_2.13-4.1.1
export PATH=$PATH:$KAFKA_HOME/bin

echo "=========================================="
echo "  Deteniendo Kafka y Zookeeper"
echo "=========================================="
echo ""

# Detener Kafka
KAFKA_PID=$(ps aux | grep kafka-server-start | grep -v grep | awk '{print $2}')
if [ -n "$KAFKA_PID" ]; then
    echo "🛑 Deteniendo Kafka (PID: $KAFKA_PID)..."
    $KAFKA_HOME/bin/kafka-server-stop.sh
    sleep 3
    # Si aún está corriendo, forzar
    if ps -p $KAFKA_PID > /dev/null 2>&1; then
        echo "   Forzando detención..."
        kill -9 $KAFKA_PID
    fi
    echo "✅ Kafka detenido"
else
    echo "⚠️  Kafka no está corriendo"
fi

# Detener Zookeeper
ZOOKEEPER_PID=$(ps aux | grep zookeeper-server-start | grep -v grep | awk '{print $2}')
if [ -n "$ZOOKEEPER_PID" ]; then
    echo "🛑 Deteniendo Zookeeper (PID: $ZOOKEEPER_PID)..."
    $KAFKA_HOME/bin/zookeeper-server-stop.sh
    sleep 2
    # Si aún está corriendo, forzar
    if ps -p $ZOOKEEPER_PID > /dev/null 2>&1; then
        echo "   Forzando detención..."
        kill -9 $ZOOKEEPER_PID
    fi
    echo "✅ Zookeeper detenido"
else
    echo "⚠️  Zookeeper no está corriendo"
fi

echo ""
echo "✅ Proceso completado"
echo ""

