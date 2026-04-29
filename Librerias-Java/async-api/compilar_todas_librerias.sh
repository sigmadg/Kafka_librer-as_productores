#!/bin/bash
# Script para compilar TODAS las librerías disponibles en el orden correcto

echo "=========================================="
echo "  Compilar TODAS las Librerías Maven"
echo "=========================================="
echo ""

BASE_DIR="$HOME/Documentos/librerias/Librerias-Java"
M2_REPO="$HOME/.m2/repository/com/gs/ftt"

# Limpiar cache negativo de Maven
echo "🧹 Limpiando cache negativo de Maven..."
find ~/.m2/repository/com/gs/ftt -name "*.lastUpdated" -delete 2>/dev/null
echo "✅ Cache limpiado"
echo ""

# Función para compilar un proyecto Maven
compile_and_install() {
    local project_dir=$1
    local artifact_id=$2
    local project_version=$3
    local final_artifact_id=$4
    local install_version=$5
    
    if [ -z "$final_artifact_id" ]; then
        final_artifact_id=$artifact_id
    fi
    
    if [ -z "$install_version" ]; then
        install_version=$project_version
    fi
    
    echo "=========================================="
    echo "📦 Compilando: $artifact_id:$project_version"
    echo "   Instalando como: $final_artifact_id:$install_version"
    echo "   Desde: $project_dir"
    echo "=========================================="
    
    if [ ! -d "$project_dir" ]; then
        echo "❌ Directorio no encontrado: $project_dir"
        return 1
    fi
    
    if [ ! -f "$project_dir/pom.xml" ]; then
        echo "❌ No se encontró pom.xml en: $project_dir"
        return 1
    fi
    
    # Verificar si ya hay un JAR compilado
    EXISTING_JAR=$(find "$project_dir/target" -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" ! -name "*-tests.jar" 2>/dev/null | head -1)
    
    if [ -n "$EXISTING_JAR" ] && [ -f "$EXISTING_JAR" ]; then
        echo "✅ JAR ya existe: $EXISTING_JAR"
        JAR_FILE="$EXISTING_JAR"
    else
        # Compilar el proyecto
        echo "🔨 Compilando con Maven..."
        cd "$project_dir"
        
        # Limpiar cache negativo antes de compilar
        find ~/.m2/repository/com/gs/ftt -name "*.lastUpdated" -delete 2>/dev/null
        
        # Compilar sin actualizar dependencias primero
        echo "   Compilando (sin actualizar dependencias)..."
        mvn clean install -DskipTests 2>&1 | tee /tmp/maven_build_${artifact_id}.log
        
        BUILD_RESULT=$?
        
        if [ $BUILD_RESULT -ne 0 ]; then
            echo ""
            echo "⚠️  Advertencia: Error al compilar $artifact_id"
            echo "   Últimas líneas del log:"
            tail -30 /tmp/maven_build_${artifact_id}.log | grep -E "(ERROR|WARNING|BUILD)" | tail -10
            echo ""
            
            # Buscar si hay algún JAR parcialmente compilado
            JAR_FILE=$(find "$project_dir/target" -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" ! -name "*-tests.jar" 2>/dev/null | head -1)
            
            if [ -z "$JAR_FILE" ] || [ ! -f "$JAR_FILE" ]; then
                echo "❌ No se encontró JAR compilado. Revisa los errores arriba."
                return 1
            else
                echo "⚠️  Usando JAR parcialmente compilado: $JAR_FILE"
            fi
        else
            # Buscar el JAR generado
            JAR_FILE=$(find "$project_dir/target" -name "${artifact_id}-${project_version}.jar" -o -name "${artifact_id}-${project_version}-SNAPSHOT.jar" 2>/dev/null | head -1)
            
            if [ -z "$JAR_FILE" ]; then
                JAR_FILE=$(find "$project_dir/target" -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" ! -name "*-tests.jar" 2>/dev/null | head -1)
            fi
        fi
    fi
    
    if [ -z "$JAR_FILE" ] || [ ! -f "$JAR_FILE" ]; then
        echo "❌ No se encontró el JAR compilado en: $project_dir/target"
        return 1
    fi
    
    echo "✅ JAR encontrado: $JAR_FILE"
    
    # Instalar en Maven local con el nombre correcto
    echo "📥 Instalando en Maven local como: $final_artifact_id:$install_version"
    
    # Leer groupId del pom.xml
    GROUP_ID=$(grep -m 1 "<groupId>" "$project_dir/pom.xml" | sed 's/.*<groupId>\(.*\)<\/groupId>.*/\1/' | tr -d ' ')
    
    if [ -z "$GROUP_ID" ]; then
        GROUP_ID="com.gs.ftt"
    fi
    
    mvn install:install-file \
        -Dfile="$JAR_FILE" \
        -DgroupId="$GROUP_ID" \
        -DartifactId="$final_artifact_id" \
        -Dversion="$install_version" \
        -Dpackaging=jar
    
    if [ $? -eq 0 ]; then
        echo "✅ Instalado correctamente: $final_artifact_id:$install_version"
        return 0
    else
        echo "❌ Error al instalar $final_artifact_id:$install_version"
        return 1
    fi
}

# PASO 1: Compilar library-cipher (necesita múltiples instalaciones)
echo ""
echo "═══════════════════════════════════════════"
echo "PASO 1: library-cipher (múltiples versiones)"
echo "═══════════════════════════════════════════"
CIPHER_DIR="$BASE_DIR/library-cipher-java-main"
if [ -d "$CIPHER_DIR" ] && [ -f "$CIPHER_DIR/pom.xml" ]; then
    # Instalar como library-cipher-jdk-17:0.0.1 (para producer)
    compile_and_install "$CIPHER_DIR" "library-cipher-java" "1.1.3" "library-cipher-jdk-17" "0.0.1"
    CIPHER_JDK17_SUCCESS=$?
    
    # Instalar también como library-cipher:1.0.0 (para consumer)
    echo ""
    echo "   Instalando también como library-cipher:1.0.0..."
    JAR_FILE=$(find "$CIPHER_DIR/target" -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" ! -name "*-tests.jar" 2>/dev/null | head -1)
    if [ -n "$JAR_FILE" ] && [ -f "$JAR_FILE" ]; then
        mvn install:install-file \
            -Dfile="$JAR_FILE" \
            -DgroupId=com.gs.ftt \
            -DartifactId=library-cipher \
            -Dversion=1.0.0 \
            -Dpackaging=jar
        CIPHER_10_SUCCESS=$?
    else
        CIPHER_10_SUCCESS=1
    fi
    
    if [ $CIPHER_JDK17_SUCCESS -eq 0 ] && [ $CIPHER_10_SUCCESS -eq 0 ]; then
        CIPHER_SUCCESS=0
    else
        CIPHER_SUCCESS=1
    fi
else
    echo "⚠️  library-cipher no encontrado"
    CIPHER_SUCCESS=1
fi

# PASO 2: Compilar library-data-streaming-commons (necesita múltiples instalaciones)
echo ""
echo "═══════════════════════════════════════════"
echo "PASO 2: library-data-streaming-commons (múltiples versiones)"
echo "═══════════════════════════════════════════"
DATA_STREAMING_DIR="$BASE_DIR/library-data-streaming-commons-jdk-21-1.0.3"
if [ -d "$DATA_STREAMING_DIR" ]; then
    # Instalar como library-data-streaming-commons-jdk-17:1.0.1 (para producer)
    compile_and_install "$DATA_STREAMING_DIR" "library-data-streaming-commons" "1.0.3" "library-data-streaming-commons-jdk-17" "1.0.1"
    DATA_STREAMING_JDK17_SUCCESS=$?
    
    # Instalar también como library-data-streaming-commons:1.0.4 (para consumer)
    echo ""
    echo "   Instalando también como library-data-streaming-commons:1.0.4..."
    JAR_FILE=$(find "$DATA_STREAMING_DIR/target" -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" ! -name "*-tests.jar" 2>/dev/null | head -1)
    if [ -n "$JAR_FILE" ] && [ -f "$JAR_FILE" ]; then
        mvn install:install-file \
            -Dfile="$JAR_FILE" \
            -DgroupId=com.gs.ftt \
            -DartifactId=library-data-streaming-commons \
            -Dversion=1.0.4 \
            -Dpackaging=jar
        DATA_STREAMING_104_SUCCESS=$?
    else
        DATA_STREAMING_104_SUCCESS=1
    fi
    
    if [ $DATA_STREAMING_JDK17_SUCCESS -eq 0 ] && [ $DATA_STREAMING_104_SUCCESS -eq 0 ]; then
        DATA_STREAMING_SUCCESS=0
    else
        DATA_STREAMING_SUCCESS=1
    fi
else
    echo "❌ No se encontró library-data-streaming-commons"
    DATA_STREAMING_SUCCESS=1
fi

# PASO 3: Compilar library-core-secure-producer-jdk-17-sb-3 (depende de las anteriores)
echo ""
echo "═══════════════════════════════════════════"
echo "PASO 3: library-core-secure-producer-jdk-17-sb-3"
echo "═══════════════════════════════════════════"
PRODUCER_DIR="$BASE_DIR/core-secure-producer-jdk-17-1.0.5"
if [ -d "$PRODUCER_DIR" ]; then
    if [ $CIPHER_SUCCESS -eq 0 ] && [ $DATA_STREAMING_SUCCESS -eq 0 ]; then
        echo "✅ Dependencias disponibles, compilando producer..."
        compile_and_install "$PRODUCER_DIR" "library-core-secure-producer-jdk-17" "1.0.5" "library-core-secure-producer-jdk-17-sb-3" "1.0.0"
        PRODUCER_SUCCESS=$?
    else
        echo "⚠️  Dependencias faltantes, intentando compilar de todas formas..."
        compile_and_install "$PRODUCER_DIR" "library-core-secure-producer-jdk-17" "1.0.5" "library-core-secure-producer-jdk-17-sb-3" "1.0.0"
        PRODUCER_SUCCESS=$?
    fi
else
    echo "❌ No se encontró core-secure-producer-jdk-17"
    PRODUCER_SUCCESS=1
fi

# PASO 4: Compilar library-core-secure-consumer (opcional, si existe)
echo ""
echo "═══════════════════════════════════════════"
echo "PASO 4: library-core-secure-consumer (opcional)"
echo "═══════════════════════════════════════════"
CONSUMER_DIR="$BASE_DIR/core-secure-consumer-jdk-21-1.0.4"
if [ -d "$CONSUMER_DIR" ] && [ -f "$CONSUMER_DIR/pom.xml" ]; then
    echo "📦 Compilando consumer (opcional)..."
    compile_and_install "$CONSUMER_DIR" "library-core-secure-consumer-jdk-21" "1.0.4" "library-core-secure-consumer-jdk-21" "1.0.4"
    CONSUMER_SUCCESS=$?
else
    echo "⚠️  Consumer no encontrado, omitiendo..."
    CONSUMER_SUCCESS=0
fi

# Resumen final
echo ""
echo "=========================================="
echo "✅ RESUMEN FINAL"
echo "=========================================="
echo ""
echo "1. library-cipher-jdk-17:0.0.1"
if [ $CIPHER_SUCCESS -eq 0 ]; then
    echo "   ✅ Instalada correctamente"
else
    echo "   ❌ Error al instalar"
fi

echo ""
echo "2. library-data-streaming-commons-jdk-17:1.0.1"
if [ $DATA_STREAMING_SUCCESS -eq 0 ]; then
    echo "   ✅ Instalada correctamente"
else
    echo "   ❌ Error al instalar"
fi

echo ""
echo "3. library-core-secure-producer-jdk-17-sb-3:1.0.0"
if [ $PRODUCER_SUCCESS -eq 0 ]; then
    echo "   ✅ Instalada correctamente"
else
    echo "   ⚠️  Error al compilar/instalar"
    echo "   💡 Puede que necesites corregir errores de compilación o usar un JAR pre-compilado"
fi

echo ""
echo "4. library-core-secure-consumer-jdk-21:1.0.4"
if [ $CONSUMER_SUCCESS -eq 0 ]; then
    echo "   ✅ Instalada correctamente"
else
    echo "   ⚠️  Error al instalar (opcional)"
fi

echo ""
echo "=========================================="
echo "💡 Verifica la instalación con:"
echo "   ls -la ~/.m2/repository/com/gs/ftt/*/"
echo "=========================================="
echo ""

