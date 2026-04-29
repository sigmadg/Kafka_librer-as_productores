#!/bin/bash
# Script para verificar e instalar dependencias Maven locales

echo "=========================================="
echo "  Verificación de Dependencias Maven"
echo "=========================================="
echo ""

REPO_BASE="$HOME/.m2/repository/com/gs/ftt"

echo "🔍 Verificando dependencias en repositorio local..."
echo ""

# Verificar library-core-secure-producer-jdk-17-sb-3
echo "1. library-core-secure-producer-jdk-17-sb-3:1.0.0"
JAR_PATH="$REPO_BASE/library-core-secure-producer-jdk-17-sb-3/1.0.0/library-core-secure-producer-jdk-17-sb-3-1.0.0.jar"
POM_PATH="$REPO_BASE/library-core-secure-producer-jdk-17-sb-3/1.0.0/library-core-secure-producer-jdk-17-sb-3-1.0.0.pom"

if [ -f "$JAR_PATH" ] && [ -f "$POM_PATH" ]; then
    echo "   ✅ JAR encontrado: $JAR_PATH"
    echo "   ✅ POM encontrado: $POM_PATH"
    ls -lh "$JAR_PATH" "$POM_PATH"
else
    echo "   ❌ Archivos NO encontrados"
    echo "   JAR: $JAR_PATH"
    echo "   POM: $POM_PATH"
fi
echo ""

# Verificar library-data-streaming-commons-jdk-17
echo "2. library-data-streaming-commons-jdk-17:1.0.1"
JAR_PATH2="$REPO_BASE/library-data-streaming-commons-jdk-17/1.0.1/library-data-streaming-commons-jdk-17-1.0.1.jar"
POM_PATH2="$REPO_BASE/library-data-streaming-commons-jdk-17/1.0.1/library-data-streaming-commons-jdk-17-1.0.1.pom"

if [ -f "$JAR_PATH2" ] && [ -f "$POM_PATH2" ]; then
    echo "   ✅ JAR encontrado: $JAR_PATH2"
    echo "   ✅ POM encontrado: $POM_PATH2"
    ls -lh "$JAR_PATH2" "$POM_PATH2"
else
    echo "   ❌ Archivos NO encontrados"
    echo "   JAR: $JAR_PATH2"
    echo "   POM: $POM_PATH2"
fi
echo ""

echo "=========================================="
echo "💡 Si los archivos NO existen, necesitas instalarlos:"
echo "=========================================="
echo ""
echo "mvn install:install-file \\"
echo "  -Dfile=/ruta/al/library-core-secure-producer-jdk-17-sb-3-1.0.0.jar \\"
echo "  -DgroupId=com.gs.ftt \\"
echo "  -DartifactId=library-core-secure-producer-jdk-17-sb-3 \\"
echo "  -Dversion=1.0.0 \\"
echo "  -Dpackaging=jar"
echo ""
echo "mvn install:install-file \\"
echo "  -Dfile=/ruta/al/library-data-streaming-commons-jdk-17-1.0.1.jar \\"
echo "  -DgroupId=com.gs.ftt \\"
echo "  -DartifactId=library-data-streaming-commons-jdk-17 \\"
echo "  -Dversion=1.0.1 \\"
echo "  -Dpackaging=jar"
echo ""

