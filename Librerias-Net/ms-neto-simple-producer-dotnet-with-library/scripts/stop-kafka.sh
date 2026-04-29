#!/bin/bash

# Script para detener Kafka

set -e

KAFKA_HOME="/home/sigmadg/kafka/kafka_2.13-4.1.1"
KAFKA_PID_FILE="/tmp/kafka.pid"

echo "=========================================="
echo "Deteniendo Kafka"
echo "=========================================="

# Detener Kafka
if [ -f "$KAFKA_PID_FILE" ] && ps -p $(cat "$KAFKA_PID_FILE") > /dev/null 2>&1; then
    echo "🛑 Deteniendo Kafka (PID: $(cat $KAFKA_PID_FILE))..."
    cd "$KAFKA_HOME"
    bin/kafka-server-stop.sh || kill $(cat "$KAFKA_PID_FILE") 2>/dev/null || true
    rm -f "$KAFKA_PID_FILE"
    echo "✅ Kafka detenido"
else
    echo "⚠️  Kafka no está ejecutándose"
fi

echo ""
echo "=========================================="
echo "Kafka detenido"
echo "=========================================="

