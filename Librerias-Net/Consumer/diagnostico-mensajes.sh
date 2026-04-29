#!/bin/bash

# Script para diagnosticar mensajes en el tópico de Kafka

TOPIC="${1:-TP-SERGIO-PRUEBA-V1-COMPRAS-ADD}"
BROKER="${2:-localhost:9092}"

echo "=========================================="
echo "🔍 DIAGNÓSTICO DE MENSAJES EN KAFKA"
echo "=========================================="
echo ""
echo "Tópico: $TOPIC"
echo "Broker: $BROKER"
echo ""

# Verificar si el tópico existe
echo "1️⃣ Verificando si el tópico existe..."
if command -v kafka-topics.sh &> /dev/null; then
    kafka-topics.sh --describe --bootstrap-server "$BROKER" --topic "$TOPIC" 2>&1
elif command -v kafka-topics &> /dev/null; then
    kafka-topics --describe --bootstrap-server "$BROKER" --topic "$TOPIC" 2>&1
else
    echo "   ⚠️ Herramientas de Kafka no encontradas"
    echo "   Buscando en ubicaciones comunes..."
    KAFKA_HOME=$(find /opt /usr/local /home -name "kafka_*" -type d 2>/dev/null | head -1)
    if [ -n "$KAFKA_HOME" ] && [ -f "$KAFKA_HOME/bin/kafka-topics.sh" ]; then
        "$KAFKA_HOME/bin/kafka-topics.sh" --describe --bootstrap-server "$BROKER" --topic "$TOPIC" 2>&1
    else
        echo "   ❌ No se encontró kafka-topics.sh"
    fi
fi
echo ""

# Verificar offsets del tópico
echo "2️⃣ Verificando offsets del tópico..."
if command -v kafka-run-class.sh &> /dev/null; then
    kafka-run-class.sh kafka.tools.GetOffsetShell --broker-list "$BROKER" --topic "$TOPIC" 2>&1
elif command -v kafka-run-class &> /dev/null; then
    kafka-run-class kafka.tools.GetOffsetShell --broker-list "$BROKER" --topic "$TOPIC" 2>&1
else
    echo "   ⚠️ kafka-run-class no encontrado"
fi
echo ""

# Intentar consumir algunos mensajes para ver su formato
echo "3️⃣ Intentando consumir mensajes (últimos 5)..."
echo "   (Esto puede tomar unos segundos)"
echo ""

if command -v kafka-console-consumer.sh &> /dev/null; then
    timeout 10s kafka-console-consumer.sh \
        --bootstrap-server "$BROKER" \
        --topic "$TOPIC" \
        --from-beginning \
        --max-messages 5 \
        --timeout-ms 5000 2>&1 | head -20
elif command -v kafka-console-consumer &> /dev/null; then
    timeout 10s kafka-console-consumer \
        --bootstrap-server "$BROKER" \
        --topic "$TOPIC" \
        --from-beginning \
        --max-messages 5 \
        --timeout-ms 5000 2>&1 | head -20
else
    echo "   ⚠️ kafka-console-consumer no encontrado"
    echo "   Buscando en ubicaciones comunes..."
    KAFKA_HOME=$(find /opt /usr/local /home -name "kafka_*" -type d 2>/dev/null | head -1)
    if [ -n "$KAFKA_HOME" ] && [ -f "$KAFKA_HOME/bin/kafka-console-consumer.sh" ]; then
        timeout 10s "$KAFKA_HOME/bin/kafka-console-consumer.sh" \
            --bootstrap-server "$BROKER" \
            --topic "$TOPIC" \
            --from-beginning \
            --max-messages 5 \
            --timeout-ms 5000 2>&1 | head -20
    else
        echo "   ❌ No se encontró kafka-console-consumer"
    fi
fi
echo ""

# Verificar grupos de consumidores
echo "4️⃣ Verificando grupos de consumidores activos..."
if command -v kafka-consumer-groups.sh &> /dev/null; then
    kafka-consumer-groups.sh --bootstrap-server "$BROKER" --list 2>&1 | grep -i "consumer\|sergio\|compras" || echo "   No se encontraron grupos relevantes"
elif command -v kafka-consumer-groups &> /dev/null; then
    kafka-consumer-groups --bootstrap-server "$BROKER" --list 2>&1 | grep -i "consumer\|sergio\|compras" || echo "   No se encontraron grupos relevantes"
else
    echo "   ⚠️ kafka-consumer-groups no encontrado"
fi
echo ""

echo "=========================================="
echo "💡 RECOMENDACIONES:"
echo "=========================================="
echo "1. Si el tópico no existe, créalo con:"
echo "   kafka-topics.sh --create --bootstrap-server $BROKER --topic $TOPIC --partitions 1 --replication-factor 1"
echo ""
echo "2. Si no hay mensajes, verifica que el producer esté enviando correctamente"
echo ""
echo "3. Si hay mensajes pero el consumer no los recibe:"
echo "   - Verifica que el GroupId del consumer sea único"
echo "   - Verifica que AutoOffsetReset esté en 'earliest' para leer desde el inicio"
echo "   - Verifica que el formato del mensaje sea compatible (JSON vs Avro)"
echo ""
echo "4. Para consumir todos los mensajes desde el inicio:"
echo "   kafka-console-consumer.sh --bootstrap-server $BROKER --topic $TOPIC --from-beginning"
echo ""

