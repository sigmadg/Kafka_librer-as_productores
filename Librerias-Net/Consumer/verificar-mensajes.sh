#!/bin/bash

echo "=========================================="
echo "Verificación de Mensajes en Kafka"
echo "=========================================="
echo ""

TOPIC="TP-SERGIO-PRUEBA-V1-COMPRAS-ADD"
GROUP="consumer-group-sergio-prueba-compras-add"

echo "📊 Estado del tópico:"
/home/sigmadg/kafka/kafka_2.13-4.1.1/bin/kafka-topics.sh --describe --bootstrap-server localhost:9092 --topic "$TOPIC" 2>&1
echo ""

echo "📊 Estado del consumer group:"
/home/sigmadg/kafka/kafka_2.13-4.1.1/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group "$GROUP" --describe 2>&1
echo ""

echo "📨 Intentando leer mensajes del tópico (últimos 10):"
timeout 5 /home/sigmadg/kafka/kafka_2.13-4.1.1/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic "$TOPIC" \
  --from-beginning \
  --max-messages 10 \
  --timeout-ms 3000 2>&1 | head -20 || echo "   ⚠️ No se encontraron mensajes o timeout"
echo ""

echo "💡 Para enviar un mensaje de prueba, usa:"
echo "   curl -X POST http://localhost:5000/api/Admin/compras-add \\"
echo "     -H 'Content-Type: application/json' \\"
echo "     -d '{\"Transaccion\":{\"Id\":\"test-123\",\"Nombre\":\"COMPRAS\",\"Accion\":\"add\"},\"Operacion\":{\"IdVenta\":\"venta-123\"}}'"
echo ""

