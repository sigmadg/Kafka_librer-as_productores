#!/bin/bash

# Script para diagnosticar la conexión con Kafka

echo "=========================================="
echo "Diagnóstico de Conexión con Kafka"
echo "=========================================="
echo ""

BROKER="${1:-localhost:9092}"

echo "🔍 Verificando puertos abiertos..."
if command -v netstat &> /dev/null; then
    netstat -tuln | grep -E "909[0-9]|2181" || echo "   No se encontraron puertos de Kafka"
elif command -v ss &> /dev/null; then
    ss -tuln | grep -E "909[0-9]|2181" || echo "   No se encontraron puertos de Kafka"
fi
echo ""

echo "🔍 Intentando conectar con telnet..."
if command -v telnet &> /dev/null; then
    timeout 2 bash -c "echo > /dev/tcp/${BROKER/:/ }" 2>/dev/null
    if [ $? -eq 0 ]; then
        echo "   ✅ Puerto $BROKER está accesible"
    else
        echo "   ❌ No se puede conectar al puerto $BROKER"
    fi
else
    echo "   ⚠️ telnet no está instalado, omitiendo prueba"
fi
echo ""

echo "🔍 Verificando si Kafka responde..."
if command -v kafka-broker-api-versions &> /dev/null; then
    kafka-broker-api-versions --bootstrap-server "$BROKER" 2>&1 | head -5
elif command -v kafka-topics.sh &> /dev/null; then
    echo "   Intentando listar tópicos..."
    kafka-topics.sh --list --bootstrap-server "$BROKER" 2>&1 | head -10
else
    echo "   ⚠️ Herramientas de Kafka no encontradas en PATH"
    echo "   Buscando en ubicaciones comunes..."
    
    # Buscar en ubicaciones comunes
    KAFKA_HOME=$(find /opt /usr/local /home -name "kafka_*" -type d 2>/dev/null | head -1)
    if [ -n "$KAFKA_HOME" ]; then
        echo "   Encontrado Kafka en: $KAFKA_HOME"
        if [ -f "$KAFKA_HOME/bin/kafka-topics.sh" ]; then
            echo "   Intentando listar tópicos..."
            "$KAFKA_HOME/bin/kafka-topics.sh" --list --bootstrap-server "$BROKER" 2>&1 | head -10
        fi
    else
        echo "   ❌ No se encontró instalación de Kafka"
    fi
fi
echo ""

echo "=========================================="
echo "Recomendaciones:"
echo "=========================================="
echo "1. Si el puerto no está accesible, verifica que Kafka esté ejecutándose"
echo "2. Si Kafka está ejecutándose pero no responde, verifica:"
echo "   - La configuración de listeners en server.properties"
echo "   - Si el broker usa SSL (puerto 9093) en lugar de Plaintext (9092)"
echo "   - Si hay firewall bloqueando la conexión"
echo "3. Verifica los logs de Kafka para más detalles"
echo ""

