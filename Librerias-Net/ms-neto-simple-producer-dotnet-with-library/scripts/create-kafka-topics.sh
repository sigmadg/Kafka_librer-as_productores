#!/bin/bash

# Script para crear los tópicos de Kafka necesarios

set -e

echo "=========================================="
echo "📝 Creando tópicos de Kafka"
echo "=========================================="
echo ""

# Verificar que Kafka esté corriendo
if ! docker ps --filter "name=kafka" --format "{{.Names}}" | grep -q kafka; then
    echo "❌ Kafka no está corriendo"
    echo "   Por favor inicia Kafka primero: ./scripts/start-kafka-docker.sh"
    exit 1
fi

# Función para crear tópico
create_topic() {
    local topic_name=$1
    local partitions=${2:-1}
    local replication=${3:-1}
    
    echo "📌 Creando tópico: $topic_name"
    
    # Intentar con kafka-topics (versión nueva)
    if docker exec kafka kafka-topics --create --if-not-exists \
        --bootstrap-server localhost:9092 \
        --topic "$topic_name" \
        --partitions "$partitions" \
        --replication-factor "$replication" 2>&1 | grep -q "Created topic\|already exists"; then
        echo "   ✅ Tópico '$topic_name' creado o ya existe"
        return 0
    fi
    
    # Fallback: intentar con kafka-topics.sh (versión antigua)
    if docker exec kafka kafka-topics.sh --create --if-not-exists \
        --bootstrap-server localhost:9092 \
        --topic "$topic_name" \
        --partitions "$partitions" \
        --replication-factor "$replication" 2>&1 | grep -q "Created topic\|already exists"; then
        echo "   ✅ Tópico '$topic_name' creado o ya existe"
        return 0
    fi
    
    echo "   ⚠️  No se pudo crear el tópico '$topic_name' (puede que ya exista)"
    return 1
}

# Crear tópicos necesarios
echo "1️⃣  Creando tópico de seguridad..."
create_topic "TP-SEGURIDAD-V1-LLAVES-ADD" 1 1

echo ""
echo "2️⃣  Creando tópico de demo..."
create_topic "TP-DEMO-TEST-V1-DEMO-ADD" 1 1

echo ""
echo "=========================================="
echo "📊 Listando tópicos existentes"
echo "=========================================="
echo ""

# Listar tópicos
if docker exec kafka kafka-topics --list --bootstrap-server localhost:9092 2>/dev/null; then
    echo ""
elif docker exec kafka kafka-topics.sh --list --bootstrap-server localhost:9092 2>/dev/null; then
    echo ""
else
    echo "⚠️  No se pudieron listar los tópicos"
fi

echo ""
echo "✅ Proceso completado"
echo ""

