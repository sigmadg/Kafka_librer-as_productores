#!/bin/bash
# Script para instalar los binarios de Kafka desde kafka_2.13-4.1.1.tgz

echo "=========================================="
echo "  Instalación de Kafka 2.13-4.1.1"
echo "=========================================="
echo ""

# Directorio de trabajo
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Verificar que el archivo existe
KAFKA_TGZ="kafka_2.13-4.1.1.tgz"
if [ ! -f "$KAFKA_TGZ" ]; then
    echo "❌ Error: No se encontró el archivo $KAFKA_TGZ"
    echo "   Asegúrate de que el archivo esté en el directorio actual: $SCRIPT_DIR"
    exit 1
fi

echo "✅ Archivo encontrado: $KAFKA_TGZ"
echo ""

# Directorio de instalación (puedes cambiarlo si prefieres otra ubicación)
INSTALL_DIR="$HOME/kafka"
KAFKA_DIR="$INSTALL_DIR/kafka_2.13-4.1.1"

# Crear directorio de instalación
echo "📁 Creando directorio de instalación: $INSTALL_DIR"
mkdir -p "$INSTALL_DIR"

# Extraer el archivo
echo ""
echo "📦 Extrayendo archivo $KAFKA_TGZ..."
tar -xzf "$KAFKA_TGZ" -C "$INSTALL_DIR"

if [ $? -eq 0 ]; then
    echo "✅ Extracción exitosa"
else
    echo "❌ Error al extraer el archivo"
    exit 1
fi

# Verificar que se extrajo correctamente
if [ ! -d "$KAFKA_DIR" ]; then
    echo "❌ Error: No se encontró el directorio $KAFKA_DIR después de la extracción"
    exit 1
fi

echo ""
echo "✅ Kafka instalado en: $KAFKA_DIR"
echo ""

# Mostrar información de los binarios
echo "📋 Binarios disponibles en: $KAFKA_DIR/bin"
echo ""
ls -lh "$KAFKA_DIR/bin" | grep -E "kafka|zookeeper" | head -10

# Crear enlaces simbólicos (opcional)
echo ""
read -p "¿Deseas crear enlaces simbólicos en /usr/local/bin? (s/n): " -n 1 -r
echo ""
if [[ $REPLY =~ ^[SsYy]$ ]]; then
    echo "🔗 Creando enlaces simbólicos..."
    sudo ln -sf "$KAFKA_DIR/bin/kafka-server-start.sh" /usr/local/bin/kafka-server-start
    sudo ln -sf "$KAFKA_DIR/bin/kafka-server-stop.sh" /usr/local/bin/kafka-server-stop
    sudo ln -sf "$KAFKA_DIR/bin/kafka-topics.sh" /usr/local/bin/kafka-topics
    sudo ln -sf "$KAFKA_DIR/bin/kafka-console-producer.sh" /usr/local/bin/kafka-console-producer
    sudo ln -sf "$KAFKA_DIR/bin/kafka-console-consumer.sh" /usr/local/bin/kafka-console-consumer
    sudo ln -sf "$KAFKA_DIR/bin/zookeeper-server-start.sh" /usr/local/bin/zookeeper-server-start
    sudo ln -sf "$KAFKA_DIR/bin/zookeeper-server-stop.sh" /usr/local/bin/zookeeper-server-stop
    echo "✅ Enlaces simbólicos creados"
fi

# Agregar al PATH (opcional)
echo ""
read -p "¿Deseas agregar Kafka al PATH en ~/.bashrc? (s/n): " -n 1 -r
echo ""
if [[ $REPLY =~ ^[SsYy]$ ]]; then
    if ! grep -q "KAFKA_HOME" ~/.bashrc; then
        echo "" >> ~/.bashrc
        echo "# Kafka" >> ~/.bashrc
        echo "export KAFKA_HOME=$KAFKA_DIR" >> ~/.bashrc
        echo "export PATH=\$PATH:\$KAFKA_HOME/bin" >> ~/.bashrc
        echo "✅ Variables de entorno agregadas a ~/.bashrc"
        echo "   Ejecuta 'source ~/.bashrc' o reinicia la terminal para aplicar los cambios"
    else
        echo "⚠️  KAFKA_HOME ya está configurado en ~/.bashrc"
    fi
fi

echo ""
echo "=========================================="
echo "✅ Instalación completada"
echo "=========================================="
echo ""
echo "📝 Ubicación: $KAFKA_DIR"
echo "📝 Binarios: $KAFKA_DIR/bin"
echo "📝 Configuración: $KAFKA_DIR/config"
echo ""
echo "💡 Para usar Kafka, puedes:"
echo "   1. Ejecutar: export KAFKA_HOME=$KAFKA_DIR"
echo "   2. Ejecutar: export PATH=\$PATH:\$KAFKA_HOME/bin"
echo "   3. O reiniciar la terminal si agregaste al PATH"
echo ""
echo "🚀 Para iniciar Zookeeper:"
echo "   $KAFKA_DIR/bin/zookeeper-server-start.sh $KAFKA_DIR/config/zookeeper.properties"
echo ""
echo "🚀 Para iniciar Kafka:"
echo "   $KAFKA_DIR/bin/kafka-server-start.sh $KAFKA_DIR/config/server.properties"
echo ""

