#!/bin/bash
# Script para instalar las librerías Java en el repositorio local de Maven

set -e

echo "=========================================="
echo "INSTALANDO LIBRERÍAS JAVA EN REPOSITORIO LOCAL"
echo "=========================================="
echo ""

BASE_DIR="/home/sigmadg/Documentos/librerias"
MVN_CMD=""

# Buscar Maven o mvnw
if command -v mvn &> /dev/null; then
    MVN_CMD="mvn"
elif [ -f "$BASE_DIR/proyecto-prueba-producer-java/mvnw" ]; then
    MVN_CMD="$BASE_DIR/proyecto-prueba-producer-java/mvnw"
else
    echo "❌ ERROR: Maven no encontrado. Por favor instala Maven o usa el wrapper."
    exit 1
fi

echo "Usando Maven: $MVN_CMD"
echo ""

# Función para instalar una librería
install_library() {
    local lib_dir=$1
    local lib_name=$2
    
    if [ ! -d "$lib_dir" ]; then
        echo "⚠️  Directorio no encontrado: $lib_dir"
        return 1
    fi
    
    echo "📦 Instalando $lib_name..."
    cd "$lib_dir"
    
    local mvn_cmd=""
    
    # Buscar mvnw en el directorio actual
    if [ -f "mvnw" ]; then
        # Crear .mvn/wrapper si no existe
        if [ ! -f ".mvn/wrapper/maven-wrapper.properties" ]; then
            mkdir -p .mvn/wrapper
            echo "distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip" > .mvn/wrapper/maven-wrapper.properties
            echo "wrapperUrl=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar" >> .mvn/wrapper/maven-wrapper.properties
        fi
        chmod +x mvnw
        mvn_cmd="./mvnw"
    # Usar mvnw del proyecto de prueba si está disponible
    elif [ -f "$BASE_DIR/proyecto-prueba-producer-java/mvnw" ]; then
        mvn_cmd="$BASE_DIR/proyecto-prueba-producer-java/mvnw"
    # Usar mvn del sistema
    elif command -v mvn &> /dev/null; then
        mvn_cmd="mvn"
    else
        echo "⚠️  Maven no disponible para $lib_name"
        return 1
    fi
    
    echo "   Usando: $mvn_cmd"
    $mvn_cmd clean install -DskipTests 2>&1 | tail -10
    
    echo ""
}

# Instalar librerías en orden de dependencias
echo "1. Instalando library-data-streaming-commons..."
install_library "$BASE_DIR/library-data-streaming-commons/library-data-streaming-commons-jdk-21-1.0.3" "library-data-streaming-commons"

echo "2. Instalando library-cipher..."
install_library "$BASE_DIR/library-cipher/library-cipher-java-main" "library-cipher"

echo "3. Instalando core-secure-producer..."
install_library "$BASE_DIR/core-secure-producer/core-secure-producer-jdk-17-1.0.5" "core-secure-producer"

echo "4. Instalando core-secure-consumer..."
install_library "$BASE_DIR/core-secure-consumer/core-secure-consumer-jdk-21-1.0.4" "core-secure-consumer"

echo "=========================================="
echo "✅ INSTALACIÓN COMPLETA"
echo "=========================================="
echo ""
echo "Ahora puedes compilar los proyectos de prueba:"
echo "  cd proyecto-prueba-producer-java && ./mvnw clean compile"
echo "  cd proyecto-prueba-consumer-java && ./mvnw clean compile"

