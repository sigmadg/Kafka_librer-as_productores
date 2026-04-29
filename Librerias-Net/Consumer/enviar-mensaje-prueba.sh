#!/bin/bash

echo "=========================================="
echo "Enviando mensaje de prueba al Producer"
echo "=========================================="
echo ""

# URL del producer
URL="http://localhost:8090/api/Admin/compras-add"

# Mensaje de prueba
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
echo "📄 Contenido del mensaje:"
echo "$JSON" | jq '.' 2>/dev/null || echo "$JSON"
echo ""

# Enviar el mensaje
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$URL" \
  -H 'Content-Type: application/json' \
  -d "$JSON")

# Separar respuesta y código HTTP
HTTP_CODE=$(echo "$RESPONSE" | tail -1)
BODY=$(echo "$RESPONSE" | sed '$d')

echo "=========================================="
echo "Respuesta del servidor:"
echo "=========================================="
echo "HTTP Code: $HTTP_CODE"
echo ""
echo "Body:"
echo "$BODY" | jq '.' 2>/dev/null || echo "$BODY"
echo ""

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Mensaje enviado exitosamente"
    echo ""
    echo "💡 El consumer debería recibir el mensaje automáticamente"
    echo "   Si el consumer está corriendo, deberías ver el mensaje en su salida"
else
    echo "❌ Error al enviar el mensaje"
    echo "   Verifica que el producer esté corriendo en el puerto 8090"
fi

