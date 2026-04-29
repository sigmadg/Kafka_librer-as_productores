#!/bin/bash

# Script para enviar un mensaje de prueba al producer

PRODUCER_URL="${1:-http://localhost:5000/compras-add}"
MESSAGE_FILE="${2:-ejemplo-mensaje-compras-add.json}"

echo "=========================================="
echo "📤 Enviando mensaje a compras-add"
echo "=========================================="
echo "URL: $PRODUCER_URL"
echo "Archivo: $MESSAGE_FILE"
echo ""

if [ ! -f "$MESSAGE_FILE" ]; then
    echo "❌ Error: Archivo $MESSAGE_FILE no encontrado"
    echo ""
    echo "Creando archivo de ejemplo..."
    cat > "$MESSAGE_FILE" << 'JSONEOF'
{
  "operation": {
    "messageId": "msg-$(date +%s)",
    "message": "{\"test\": \"data\", \"value\": 123}",
    "timestamp": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  },
  "transaction": {
    "id": "txn-$(date +%s)",
    "fechaHora": "$(date -u +%Y-%m-%dT%H:%M:%SZ)",
    "nombre": "Test Transaction",
    "accion": "ADD",
    "fechaInicioProceso": "$(date -u +%Y-%m-%dT%H:%M:%SZ)",
    "fechaFinProceso": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  }
}
JSONEOF
    echo "✅ Archivo creado: $MESSAGE_FILE"
    echo ""
fi

echo "Enviando mensaje..."
echo ""

response=$(curl -s -w "\nHTTP_CODE:%{http_code}" -X POST "$PRODUCER_URL" \
  -H "Content-Type: application/json" \
  -d @"$MESSAGE_FILE")

http_code=$(echo "$response" | grep "HTTP_CODE" | cut -d: -f2)
body=$(echo "$response" | sed '/HTTP_CODE/d')

echo "Respuesta del servidor:"
echo "$body" | jq . 2>/dev/null || echo "$body"
echo ""
echo "HTTP Status: $http_code"
echo ""

if [ "$http_code" = "200" ]; then
    echo "✅ Mensaje enviado exitosamente"
    echo ""
    echo "💡 Ahora ejecuta el consumer para ver el mensaje:"
    echo "   cd Consumer && dotnet run"
else
    echo "❌ Error al enviar mensaje (HTTP $http_code)"
fi

