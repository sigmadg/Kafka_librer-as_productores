#!/bin/bash

# Script para iniciar Kafka (modo KRaft - sin Zookeeper)

set -e

KAFKA_HOME="/home/sigmadg/kafka/kafka_2.13-4.1.1"
KAFKA_PID_FILE="/tmp/kafka.pid"

echo "=========================================="
echo "Iniciando Kafka (modo KRaft)"
echo "=========================================="

# Verificar si Kafka ya está ejecutándose
if [ -f "$KAFKA_PID_FILE" ] && ps -p $(cat "$KAFKA_PID_FILE") > /dev/null 2>&1; then
    echo "⚠️  Kafka ya está ejecutándose (PID: $(cat $KAFKA_PID_FILE))"
else
    echo "🚀 Iniciando Kafka..."
    cd "$KAFKA_HOME"
    nohup bin/kafka-server-start.sh config/server.properties > /tmp/kafka.log 2>&1 &
    KAFKA_PID=$!
    echo $KAFKA_PID > "$KAFKA_PID_FILE"
    echo "✅ Kafka iniciado (PID: $KAFKA_PID)"
    echo "   Esperando a que Kafka esté listo..."
    sleep 10
fi

# Verificar que está ejecutándose
echo ""
echo "📊 Verificando estado..."
if netstat -tuln 2>/dev/null | grep -q ":9092" || ss -tuln 2>/dev/null | grep -q ":9092"; then
    echo "✅ Kafka está escuchando en puerto 9092"
else
    echo "❌ Kafka no está escuchando en puerto 9092"
    echo "   Revisa los logs en /tmp/kafka.log"
    echo "   Puede tardar unos segundos más en iniciar..."
fi

echo ""
echo "=========================================="
echo "Kafka iniciado"
echo "=========================================="
echo ""
echo "Para detenerlo, ejecuta:"
echo "  ./scripts/stop-kafka.sh"
echo ""
echo "Para ver los logs:"
echo "  tail -f /tmp/kafka.log"

