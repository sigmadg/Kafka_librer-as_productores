#!/bin/bash
# Script para instalar dependencias Maven locales

echo "=========================================="
echo "  Instalación de Dependencias Maven"
echo "=========================================="
echo ""

# Buscar los archivos JAR
echo "🔍 Buscando archivos JAR..."
echo ""

JAR1=$(find ~ -name "*library-core-secure-producer-jdk-17-sb-3*.jar" 2>/dev/null | grep -v ".m2" | head -1)
JAR2=$(find ~ -name "*library-data-streaming-commons-jdk-17*.jar" 2>/dev/null | grep -v ".m2" | head -1)

if [ -z "$JAR1" ]; then
    echo "❌ No se encontró library-core-secure-producer-jdk-17-sb-3-1.0.0.jar"
    echo ""
    read -p "¿Tienes el archivo JAR? Ingresa la ruta completa (o presiona Enter para omitir): " JAR1
fi

if [ -z "$JAR2" ]; then
    echo "❌ No se encontró library-data-streaming-commons-jdk-17-1.0.1.jar"
    echo ""
    read -p "¿Tienes el archivo JAR? Ingresa la ruta completa (o presiona Enter para omitir): " JAR2
fi

echo ""
echo "=========================================="
echo "📦 Instalando dependencias..."
echo "=========================================="
echo ""

# Instalar primera dependencia
if [ -n "$JAR1" ] && [ -f "$JAR1" ]; then
    echo "Instalando: library-core-secure-producer-jdk-17-sb-3:1.0.0"
    echo "Desde: $JAR1"
    mvn install:install-file \
        -Dfile="$JAR1" \
        -DgroupId=com.gs.ftt \
        -DartifactId=library-core-secure-producer-jdk-17-sb-3 \
        -Dversion=1.0.0 \
        -Dpackaging=jar
    
    if [ $? -eq 0 ]; then
        echo "✅ Instalado correctamente"
    else
        echo "❌ Error al instalar"
    fi
    echo ""
else
    echo "⚠️  Omitiendo library-core-secure-producer-jdk-17-sb-3 (archivo no encontrado)"
    echo ""
fi

# Instalar segunda dependencia
if [ -n "$JAR2" ] && [ -f "$JAR2" ]; then
    echo "Instalando: library-data-streaming-commons-jdk-17:1.0.1"
    echo "Desde: $JAR2"
    mvn install:install-file \
        -Dfile="$JAR2" \
        -DgroupId=com.gs.ftt \
        -DartifactId=library-data-streaming-commons-jdk-17 \
        -Dversion=1.0.1 \
        -Dpackaging=jar
    
    if [ $? -eq 0 ]; then
        echo "✅ Instalado correctamente"
    else
        echo "❌ Error al instalar"
    fi
    echo ""
else
    echo "⚠️  Omitiendo library-data-streaming-commons-jdk-17 (archivo no encontrado)"
    echo ""
fi

echo "=========================================="
echo "✅ Proceso completado"
echo "=========================================="
echo ""
echo "💡 Verifica la instalación con:"
echo "   ./verificar_dependencias_maven.sh"
echo ""

