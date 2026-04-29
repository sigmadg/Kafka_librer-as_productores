#!/bin/bash

TOPIC="${1:-TP-SERGIO-PRUEBA-V1-COMPRAS-ADD}"
BROKER="${2:-localhost:9092}"

echo "=========================================="
echo "🔍 VERIFICACIÓN DETALLADA DE MENSAJES"
echo "=========================================="
echo ""

# Método 1: Usar kafka-console-consumer con timeout más largo
echo "1️⃣ Intentando consumir mensajes (timeout 15s)..."
if command -v kafka-console-consumer.sh &> /dev/null; then
    timeout 15s kafka-console-consumer.sh \
        --bootstrap-server "$BROKER" \
        --topic "$TOPIC" \
        --from-beginning \
        --max-messages 10 \
        --timeout-ms 15000 2>&1 | head -30
elif command -v kafka-console-consumer &> /dev/null; then
    timeout 15s kafka-console-consumer \
        --bootstrap-server "$BROKER" \
        --topic "$TOPIC" \
        --from-beginning \
        --max-messages 10 \
        --timeout-ms 15000 2>&1 | head -30
else
    KAFKA_HOME=$(find /opt /usr/local /home -name "kafka_*" -type d 2>/dev/null | head -1)
    if [ -n "$KAFKA_HOME" ] && [ -f "$KAFKA_HOME/bin/kafka-console-consumer.sh" ]; then
        timeout 15s "$KAFKA_HOME/bin/kafka-console-consumer.sh" \
            --bootstrap-server "$BROKER" \
            --topic "$TOPIC" \
            --from-beginning \
            --max-messages 10 \
            --timeout-ms 15000 2>&1 | head -30
    fi
fi
echo ""

# Método 2: Verificar offsets usando kafka-consumer-groups
echo "2️⃣ Verificando offsets del grupo de consumidores..."
GROUP_ID="consumer-group-sergio-prueba-compras-add"
if command -v kafka-consumer-groups.sh &> /dev/null; then
    echo "   Grupo: $GROUP_ID"
    kafka-consumer-groups.sh --bootstrap-server "$BROKER" \
        --group "$GROUP_ID" \
        --describe 2>&1 | head -20
elif command -v kafka-consumer-groups &> /dev/null; then
    echo "   Grupo: $GROUP_ID"
    kafka-consumer-groups --bootstrap-server "$BROKER" \
        --group "$GROUP_ID" \
        --describe 2>&1 | head -20
else
    KAFKA_HOME=$(find /opt /usr/local /home -name "kafka_*" -type d 2>/dev/null | head -1)
    if [ -n "$KAFKA_HOME" ] && [ -f "$KAFKA_HOME/bin/kafka-consumer-groups.sh" ]; then
        echo "   Grupo: $GROUP_ID"
        "$KAFKA_HOME/bin/kafka-consumer-groups.sh" --bootstrap-server "$BROKER" \
            --group "$GROUP_ID" \
            --describe 2>&1 | head -20
    fi
fi
echo ""

# Método 3: Verificar con un consumer temporal con nuevo grupo
echo "3️⃣ Intentando consumir con un grupo nuevo (debería leer desde earliest)..."
NEW_GROUP="test-verify-$(date +%s)"
if command -v kafka-console-consumer.sh &> /dev/null; then
    timeout 10s kafka-console-consumer.sh \
        --bootstrap-server "$BROKER" \
        --topic "$TOPIC" \
        --group "$NEW_GROUP" \
        --from-beginning \
        --max-messages 5 \
        --timeout-ms 10000 2>&1 | head -20
fi
echo ""

echo "=========================================="
echo "💡 INTERPRETACIÓN:"
echo "=========================================="
echo "Si no se consumieron mensajes en ningún método:"
echo "  - El tópico está vacío (no hay mensajes)"
echo "  - El producer no está enviando mensajes realmente"
echo "  - O hay un problema de formato/serializador"
echo ""
echo "Si se consumieron mensajes en el método 3 pero no en otros:"
echo "  - Hay un problema con el offset guardado del grupo original"
echo "  - Solución: Cambiar el GroupId en appsettings.json"
echo ""
