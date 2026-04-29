#!/bin/bash
# Script para verificar el estado de Kafka

export KAFKA_HOME=~/kafka/kafka_2.13-4.1.1
export PATH=$PATH:$KAFKA_HOME/bin

echo "=========================================="
echo "  Verificación de Kafka"
echo "=========================================="
echo ""

# Verificar procesos
echo "📋 Procesos de Kafka:"
# Buscar proceso Java de Kafka (puede ser kafka-server-start.sh o el proceso Java directamente)
KAFKA_PID=$(ps aux | grep -E "[j]ava.*kafka\.Kafka|[k]afka-server-start" | grep -v grep | awk '{print $2}' | head -1)
if [ -n "$KAFKA_PID" ]; then
    echo "   ✅ Kafka corriendo (PID: $KAFKA_PID)"
    ps aux | grep -E "[j]ava.*kafka\.Kafka" | grep -v grep | awk '{print "      Comando: " substr($0, index($0,$11))}'
else
    echo "   ❌ Kafka no está corriendo"
fi
echo ""

# Verificar puertos
echo "🌐 Puertos:"
if netstat -tuln 2>/dev/null | grep -q 9092 || ss -tuln 2>/dev/null | grep -q 9092; then
    echo "   ✅ Puerto 9092 (Kafka): ABIERTO"
    netstat -tuln 2>/dev/null | grep 9092 || ss -tuln 2>/dev/null | grep 9092
else
    echo "   ❌ Puerto 9092 (Kafka): CERRADO"
fi
echo ""

# Verificar conexión
echo "🔍 Verificando conexión a Kafka..."
if timeout 3 kafka-topics.sh --list --bootstrap-server localhost:9092 >/dev/null 2>&1; then
    echo "   ✅ Kafka responde correctamente"
    echo ""
    echo "📋 Topics disponibles:"
    kafka-topics.sh --list --bootstrap-server localhost:9092 2>&1 | sed 's/^/   /'
else
    echo "   ❌ Kafka no responde"
    echo "   💡 Intenta: ./iniciar_kafka_local.sh"
fi
echo ""

# Verificar puerto 9090 (Flask)
echo "🌐 Puerto 9090 (Flask):"
if netstat -tuln 2>/dev/null | grep -q 9090 || ss -tuln 2>/dev/null | grep -q 9090; then
    echo "   ⚠️  Puerto 9090 en uso:"
    lsof -i :9090 2>/dev/null | grep -v COMMAND | awk '{print "      PID", $2, "-", $1}'
    echo "   💡 Si necesitas liberarlo: kill -9 <PID>"
else
    echo "   ✅ Puerto 9090 libre"
fi
echo ""

