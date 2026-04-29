#!/bin/bash

echo "=========================================="
echo "Test del Producer y Consumer"
echo "=========================================="
echo ""

# Verificar que el producer esté corriendo
echo "1️⃣ Verificando que el producer esté corriendo..."
if curl -s http://localhost:8090/swagger/index.html > /dev/null 2>&1; then
    echo "   ✅ Producer está corriendo en http://localhost:8090"
else
    echo "   ❌ Producer NO está corriendo en http://localhost:8090"
    echo "   💡 Inicia el producer con: cd ../ms-neto-simple-producer-dotnet-with-library && dotnet run"
    exit 1
fi
echo ""

# Verificar que Kafka esté corriendo
echo "2️⃣ Verificando que Kafka esté corriendo..."
if docker ps | grep -q kafka; then
    echo "   ✅ Kafka está corriendo"
else
    echo "   ❌ Kafka NO está corriendo"
    echo "   💡 Inicia Kafka con: docker start kafka"
    exit 1
fi
echo ""

# Verificar estado del tópico antes
echo "3️⃣ Estado del tópico ANTES de enviar mensaje:"
BEFORE=$(/home/sigmadg/kafka/kafka_2.13-4.1.1/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group consumer-group-sergio-prueba-compras-add --describe 2>&1 | grep "LOG-END-OFFSET" | awk '{print $6}')
echo "   LOG-END-OFFSET antes: $BEFORE"
echo ""

# Enviar mensaje
echo "4️⃣ Enviando mensaje al producer..."
JSON='{"Transaccion":{"Id":"test-'$(date +%s)'","Nombre":"COMPRAS","Accion":"add"},"Operacion":{"IdVenta":"venta-test-'$(date +%s)'"}}'

RESPONSE=$(curl -s -w "\nHTTP_CODE:%{http_code}" -X POST http://localhost:8090/ventas-add \
  -H 'Content-Type: application/json' \
  -d "$JSON")

HTTP_CODE=$(echo "$RESPONSE" | grep "HTTP_CODE" | cut -d: -f2)
BODY=$(echo "$RESPONSE" | grep -v "HTTP_CODE")

echo "   HTTP Code: $HTTP_CODE"
if [ -n "$BODY" ]; then
    echo "   Response: $BODY"
fi
echo ""

# Esperar un momento para que el mensaje se procese
echo "5️⃣ Esperando 2 segundos para que el mensaje se procese..."
sleep 2
echo ""

# Verificar estado del tópico después
echo "6️⃣ Estado del tópico DESPUÉS de enviar mensaje:"
AFTER=$(/home/sigmadg/kafka/kafka_2.13-4.1.1/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group consumer-group-sergio-prueba-compras-add --describe 2>&1 | grep "LOG-END-OFFSET" | awk '{print $6}')
echo "   LOG-END-OFFSET después: $AFTER"
echo ""

if [ "$BEFORE" != "$AFTER" ] && [ "$AFTER" != "-" ] && [ -n "$AFTER" ]; then
    echo "✅ ¡ÉXITO! El mensaje fue enviado a Kafka"
    echo "   Offset antes: $BEFORE"
    echo "   Offset después: $AFTER"
    echo ""
    echo "💡 Si el consumer está corriendo, debería recibir el mensaje automáticamente"
else
    echo "⚠️ El mensaje puede no haberse enviado correctamente"
    echo "   Verifica los logs del producer para más detalles"
fi
echo ""

