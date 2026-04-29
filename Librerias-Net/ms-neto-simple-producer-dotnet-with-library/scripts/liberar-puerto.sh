#!/bin/bash

# Script para liberar el puerto 8090

PORT=${1:-8090}

echo "🔓 Liberando puerto $PORT..."

# Buscar procesos usando el puerto
PIDS=$(lsof -ti:$PORT 2>/dev/null)

if [ -z "$PIDS" ]; then
    echo "✅ Puerto $PORT ya está disponible"
    exit 0
fi

echo "📋 Procesos usando el puerto $PORT:"
lsof -i:$PORT

echo ""
read -p "¿Deseas detener estos procesos? (s/n): " -n 1 -r
echo ""

if [[ $REPLY =~ ^[Ss]$ ]]; then
    echo "🛑 Deteniendo procesos..."
    echo "$PIDS" | xargs kill -9 2>/dev/null
    sleep 2
    
    # Verificar
    if lsof -ti:$PORT > /dev/null 2>&1; then
        echo "⚠️  Algunos procesos no se detuvieron. Intenta manualmente:"
        echo "   sudo kill -9 $PIDS"
    else
        echo "✅ Puerto $PORT liberado correctamente"
    fi
else
    echo "❌ Operación cancelada"
    exit 1
fi

