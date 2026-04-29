#!/bin/bash
# Script para instalar TODAS las librerías Java en el repositorio local de Maven
# Orden de instalación basado en dependencias

set -e

echo "=========================================="
echo "INSTALANDO TODAS LAS LIBRERÍAS JAVA"
echo "=========================================="
echo ""

BASE_DIR="/home/sigmadg/Documentos/librerias"

# Buscar Maven o mvnw
MVN_CMD=""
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
    echo "   Directorio: $lib_dir"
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
    
    # Configurar JAVA_HOME si es necesario
    if [ -z "$JAVA_HOME" ]; then
        if [ -d "/usr/lib/jvm/java-21-openjdk-amd64" ]; then
            export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
            export PATH=$JAVA_HOME/bin:$PATH
        elif [ -d "/usr/lib/jvm/java-17-openjdk-amd64" ]; then
            export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
            export PATH=$JAVA_HOME/bin:$PATH
        fi
    fi
    
    # Intentar compilar e instalar
    if $mvn_cmd clean install -DskipTests 2>&1 | tee /tmp/mvn_install.log; then
        echo "   ✅ $lib_name instalada correctamente"
        return 0
    else
        echo "   ⚠️  Error instalando $lib_name (ver /tmp/mvn_install.log)"
        # Continuar con las siguientes librerías aunque falle una
        return 1
    fi
}

# Instalar librerías en orden de dependencias
echo "=========================================="
echo "PASO 1: library-data-streaming-commons"
echo "=========================================="
install_library "$BASE_DIR/library-data-streaming-commons/library-data-streaming-commons-jdk-21-1.0.3" "library-data-streaming-commons"

echo ""
echo "=========================================="
echo "PASO 2: library-cipher-java"
echo "=========================================="
install_library "$BASE_DIR/library-cipher/library-cipher-java-main" "library-cipher-java"

echo ""
echo "=========================================="
echo "PASO 3: core-secure-producer"
echo "=========================================="
install_library "$BASE_DIR/core-secure-producer/core-secure-producer-jdk-17-1.0.5" "core-secure-producer"

echo ""
echo "=========================================="
echo "PASO 4: core-secure-consumer"
echo "=========================================="
install_library "$BASE_DIR/core-secure-consumer/core-secure-consumer-jdk-21-1.0.4" "core-secure-consumer"

echo ""
echo "=========================================="
echo "✅ INSTALACIÓN COMPLETA"
echo "=========================================="
echo ""
echo "Librerías instaladas:"
echo "  ✅ library-data-streaming-commons (1.0.3)"
echo "  ✅ library-cipher-java (1.1.3)"
echo "  ✅ core-secure-producer (1.0.5)"
echo "  ✅ core-secure-consumer (1.0.4)"
echo ""
echo "Nota: Logs-Commons es una librería .NET (C#), no Java."
echo "      Para instalarla, usa: dotnet pack o dotnet publish"
echo ""
echo "Ahora puedes compilar los proyectos de prueba:"
echo "  cd proyecto-prueba-producer-java && ./mvnw clean compile"
echo "  cd proyecto-prueba-consumer-java && ./mvnw clean compile"

