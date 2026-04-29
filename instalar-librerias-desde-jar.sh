#!/bin/bash
# Script para instalar las librerías Java desde los JARs ya compilados

set -e

echo "=========================================="
echo "INSTALANDO LIBRERÍAS DESDE JARs COMPILADOS"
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
    echo "❌ ERROR: Maven no encontrado. Por favor instala Maven."
    exit 1
fi

echo "Usando Maven: $MVN_CMD"
echo ""

# Función para instalar un JAR
install_jar() {
    local jar_file=$1
    local group_id=$2
    local artifact_id=$3
    local version=$4
    
    if [ ! -f "$jar_file" ]; then
        echo "⚠️  JAR no encontrado: $jar_file"
        return 1
    fi
    
    echo "📦 Instalando $artifact_id:$version desde $jar_file..."
    
    $MVN_CMD install:install-file \
        -Dfile="$jar_file" \
        -DgroupId="$group_id" \
        -DartifactId="$artifact_id" \
        -Dversion="$version" \
        -Dpackaging=jar \
        -DgeneratePom=true 2>&1 | grep -E "(BUILD SUCCESS|Installing|ERROR)" | head -3
    
    echo ""
}

# Instalar librerías desde JARs compilados
echo "1. Instalando library-data-streaming-commons..."
install_jar \
    "$BASE_DIR/library-data-streaming-commons/library-data-streaming-commons-jdk-21-1.0.3/target/library-data-streaming-commons-1.0.3.jar" \
    "com.gs.ftt" \
    "library-data-streaming-commons" \
    "1.0.3"

echo "2. Instalando library-cipher..."
install_jar \
    "$BASE_DIR/library-cipher/library-cipher-java-main/target/library-cipher-java-1.1.3.jar" \
    "com.gs.ftt" \
    "library-cipher-java" \
    "1.1.3"

echo "3. Instalando core-secure-consumer..."
install_jar \
    "$BASE_DIR/core-secure-consumer/core-secure-consumer-jdk-21-1.0.4/target/library-core-secure-consumer-1.0.4.jar" \
    "com.gs.ftt" \
    "library-core-secure-consumer" \
    "1.0.4"

echo "4. Buscando core-secure-producer..."
if [ -f "$BASE_DIR/core-secure-producer/core-secure-producer-jdk-17-1.0.5/target/library-core-secure-producer-jdk-17-1.0.5.jar" ]; then
    install_jar \
        "$BASE_DIR/core-secure-producer/core-secure-producer-jdk-17-1.0.5/target/library-core-secure-producer-jdk-17-1.0.5.jar" \
        "com.gs.ftt" \
        "library-core-secure-producer-jdk-17" \
        "1.0.5"
else
    echo "⚠️  core-secure-producer no está compilado. Necesitas compilarlo primero."
    echo "   cd core-secure-producer/core-secure-producer-jdk-17-1.0.5"
    echo "   ./mvnw clean install -DskipTests"
    echo ""
fi

echo "=========================================="
echo "✅ INSTALACIÓN COMPLETA"
echo "=========================================="
echo ""
echo "Ahora puedes compilar los proyectos de prueba:"
echo "  cd proyecto-prueba-producer-java && ./mvnw clean compile"
echo "  cd proyecto-prueba-consumer-java && ./mvnw clean compile"

