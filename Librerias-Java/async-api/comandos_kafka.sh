#!/bin/bash
# Script con comandos útiles para gestionar Kafka

echo "=========================================="
echo "  Comandos Útiles para Kafka"
echo "=========================================="
echo ""

case "$1" in
    start)
        echo "🚀 Iniciando Kafka y Zookeeper..."
        docker start zookeeper
        sleep 2
        docker start kafka
        sleep 3
        echo "✅ Kafka iniciado"
        docker ps | grep -E "kafka|zookeeper"
        ;;
    stop)
        echo "🛑 Deteniendo Kafka y Zookeeper..."
        docker stop kafka
        docker stop zookeeper
        echo "✅ Kafka detenido"
        ;;
    restart)
        echo "🔄 Reiniciando Kafka y Zookeeper..."
        docker restart zookeeper
        sleep 2
        docker restart kafka
        sleep 3
        echo "✅ Kafka reiniciado"
        docker ps | grep -E "kafka|zookeeper"
        ;;
    status)
        echo "📊 Estado de Kafka:"
        docker ps | grep -E "kafka|zookeeper"
        echo ""
        echo "📋 Logs recientes de Kafka:"
        docker logs kafka --tail 5 2>&1
        ;;
    logs)
        echo "📋 Logs de Kafka (Ctrl+C para salir):"
        docker logs -f kafka
        ;;
    remove)
        echo "🗑️  Eliminando contenedores de Kafka..."
        docker stop kafka zookeeper 2>/dev/null
        docker rm kafka zookeeper 2>/dev/null
        echo "✅ Contenedores eliminados"
        ;;
    *)
        echo "Uso: $0 {start|stop|restart|status|logs|remove}"
        echo ""
        echo "Comandos disponibles:"
        echo "  start   - Iniciar Kafka y Zookeeper"
        echo "  stop    - Detener Kafka y Zookeeper"
        echo "  restart - Reiniciar Kafka y Zookeeper"
        echo "  status  - Ver estado de los contenedores"
        echo "  logs    - Ver logs de Kafka en tiempo real"
        echo "  remove  - Eliminar contenedores (detiene y elimina)"
        exit 1
        ;;
esac

