#!/bin/bash

# Ejemplos de comandos curl para consumir mensajes de Kafka

BASE_URL="http://localhost:8090/api/Admin"

echo "=========================================="
echo "Ejemplos de cURL para consumir mensajes"
echo "=========================================="
echo ""

# 1. Consumir un solo mensaje (default)
echo "1. Consumir un mensaje (default):"
echo "curl -X GET \"$BASE_URL/consume\""
echo ""

# 2. Consumir un mensaje con timeout personalizado
echo "2. Consumir un mensaje con timeout de 10 segundos:"
echo "curl -X GET \"$BASE_URL/consume?timeout=10\""
echo ""

# 3. Consumir un mensaje de un tópico específico
echo "3. Consumir un mensaje de un tópico específico:"
echo "curl -X GET \"$BASE_URL/consume?topic=TP-DEMO-TEST-V1-DEMO-ADD\""
echo ""

# 4. Consumir múltiples mensajes
echo "4. Consumir hasta 10 mensajes (default):"
echo "curl -X GET \"$BASE_URL/consume-multiple\""
echo ""

# 5. Consumir múltiples mensajes con parámetros
echo "5. Consumir hasta 5 mensajes con timeout de 15 segundos:"
echo "curl -X GET \"$BASE_URL/consume-multiple?maxMessages=5&timeout=15\""
echo ""

# 6. Consumir y formatear con jq
echo "6. Consumir y formatear JSON (requiere jq):"
echo "curl -s -X GET \"$BASE_URL/consume\" | jq"
echo ""

# 7. Consumir y mostrar solo el valor
echo "7. Consumir y mostrar solo el valor del mensaje:"
echo "curl -s -X GET \"$BASE_URL/consume\" | jq -r '.value'"
echo ""

echo "=========================================="
echo "Para más información, consulta:"
echo "  CURL_CONSUMER.md"
echo "=========================================="

