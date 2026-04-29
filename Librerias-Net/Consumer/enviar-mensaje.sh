#!/bin/bash

# Script para enviar un mensaje al producer
# El endpoint correcto es /ventas-add (no /api/Admin/compras-add)

URL="http://localhost:8090/ventas-add"

JSON='{
  "Transaccion": {
    "Id": "test-'$(date +%s)'",
    "Nombre": "COMPRAS",
    "Accion": "add",
    "FechaHora": "'$(date -Iseconds)'"
  },
  "Operacion": {
    "IdVenta": "venta-test-'$(date +%s)'",
    "IdTienda": 1,
    "MontoTotalVenta": "100.00"
  }
}'

echo "📤 Enviando mensaje a: $URL"
echo ""
echo "📄 Mensaje:"
echo "$JSON" | jq '.' 2>/dev/null || echo "$JSON"
echo ""

RESPONSE=$(curl -s -w "\nHTTP_CODE:%{http_code}" -X POST "$URL" \
  -H 'Content-Type: application/json' \
  -d "$JSON")

HTTP_CODE=$(echo "$RESPONSE" | grep "HTTP_CODE" | cut -d: -f2)
BODY=$(echo "$RESPONSE" | grep -v "HTTP_CODE")

echo "=========================================="
echo "Respuesta:"
echo "=========================================="
echo "HTTP Code: $HTTP_CODE"
echo "Body: $BODY"
echo ""

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Mensaje enviado al producer"
    echo ""
    echo "⏳ Esperando 3 segundos para que se procese..."
    sleep 3
    echo ""
    echo "📊 Verificando si el mensaje llegó a Kafka:"
    /home/sigmadg/kafka/kafka_2.13-4.1.1/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group consumer-group-sergio-prueba-compras-add --describe 2>&1 | grep "LOG-END-OFFSET"
    echo ""
    echo "💡 Si el consumer está corriendo, debería recibir el mensaje automáticamente"
else
    echo "❌ Error al enviar el mensaje (HTTP $HTTP_CODE)"
fi

