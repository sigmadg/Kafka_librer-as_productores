#!/bin/bash
# Script para compilar e instalar las librerías necesarias en Maven local

echo "=========================================="
echo "  Compilar e Instalar Librerías Maven"
echo "=========================================="
echo ""

BASE_DIR="$HOME/Documentos/librerias/Librerias-Java"
M2_REPO="$HOME/.m2/repository/com/gs/ftt"

# Función para compilar un proyecto Maven
compile_and_install() {
    local project_dir=$1
    local artifact_id=$2
    local project_version=$3  # Versión del proyecto
    local final_artifact_id=$4  # Nombre final para instalar (puede ser diferente)
    local install_version=$5  # Versión para instalar (puede ser diferente)
    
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
    
    # Compilar el proyecto
    echo "🔨 Compilando con Maven..."
    cd "$project_dir"
    
    # Limpiar cache negativo de Maven antes de compilar
    echo "   Limpiando cache negativo de Maven..."
    find ~/.m2/repository/com/gs/ftt -name "*.lastUpdated" -delete 2>/dev/null
    
    # Compilar sin -U primero (usa repositorio local primero)
    echo "   Compilando (sin actualizar dependencias)..."
    mvn clean install -DskipTests 2>&1 | tee /tmp/maven_build.log
    
    BUILD_RESULT=$?
    
    # Si falla, mostrar los últimos 30 líneas del log
    if [ $BUILD_RESULT -ne 0 ]; then
        echo ""
        echo "❌ Error al compilar $artifact_id"
        echo "   Últimas líneas del log:"
        tail -30 /tmp/maven_build.log
        echo ""
        echo "   Puede que falten dependencias. Revisa los errores arriba."
        return 1
    fi
    
    # Buscar el JAR generado
    JAR_FILE=$(find "$project_dir/target" -name "${artifact_id}-${project_version}.jar" -o -name "${artifact_id}-${project_version}-SNAPSHOT.jar" 2>/dev/null | head -1)
    
    if [ -z "$JAR_FILE" ]; then
        # Buscar cualquier JAR en target (excepto sources y javadoc)
        JAR_FILE=$(find "$project_dir/target" -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" ! -name "*-tests.jar" 2>/dev/null | head -1)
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

# Limpiar cache de Maven para evitar problemas
echo "🧹 Limpiando cache de Maven..."
rm -f ~/.m2/repository/com/gs/ftt/library-data-streaming-commons-jdk-17/1.0.1/*.lastUpdated 2>/dev/null
rm -f ~/.m2/repository/com/gs/ftt/library-cipher-jdk-17/0.0.1/*.lastUpdated 2>/dev/null
echo "✅ Cache limpiado"
echo ""

# 1. Compilar library-cipher-jdk-17 (si existe, es dependencia del producer)
echo "🔍 Buscando library-cipher para JDK 17..."
CIPHER_DIR="$BASE_DIR/library-cipher-java-main"

if [ -d "$CIPHER_DIR" ] && [ -f "$CIPHER_DIR/pom.xml" ]; then
    # Leer artifactId y version del pom.xml
    CIPHER_ARTIFACT=$(grep -m 1 "<artifactId>" "$CIPHER_DIR/pom.xml" | sed 's/.*<artifactId>\(.*\)<\/artifactId>.*/\1/' | tr -d ' ')
    CIPHER_VERSION=$(grep -m 1 "<version>" "$CIPHER_DIR/pom.xml" | head -1 | sed 's/.*<version>\(.*\)<\/version>.*/\1/' | tr -d ' ')
    
    # Si no encuentra versión o es 0.0.0, usar 0.0.1
    if [ -z "$CIPHER_VERSION" ] || [ "$CIPHER_VERSION" = "0.0.0-SNAPSHOT" ] || [ "$CIPHER_VERSION" = "0.0.0" ]; then
        CIPHER_VERSION="0.0.1"
    fi
    
    echo "📦 Compilando library-cipher..."
    compile_and_install "$CIPHER_DIR" "$CIPHER_ARTIFACT" "$CIPHER_VERSION" "library-cipher-jdk-17" "0.0.1"
    
    if [ $? -eq 0 ]; then
        echo "✅ library-cipher-jdk-17 instalado correctamente"
    else
        echo "⚠️  Error al instalar library-cipher-jdk-17"
        echo "   Continuando, pero el producer puede fallar si lo necesita..."
    fi
else
    echo "⚠️  library-cipher no encontrado, continuando sin él..."
    echo "   (Puede que el producer no lo necesite o esté en otro lugar)"
fi

# 2. Compilar library-data-streaming-commons-jdk-17 (dependencia del producer)
echo ""
echo "🔍 Buscando library-data-streaming-commons para JDK 17..."
DATA_STREAMING_DIR="$BASE_DIR/library-data-streaming-commons-jdk-21-1.0.3"

if [ -d "$DATA_STREAMING_DIR" ]; then
    # Usaremos la versión JDK 21 pero la instalaremos como jdk-17 versión 1.0.1
    echo "⚠️  Usando versión JDK 21, instalando como library-data-streaming-commons-jdk-17:1.0.1..."
    compile_and_install "$DATA_STREAMING_DIR" "library-data-streaming-commons" "1.0.3" "library-data-streaming-commons-jdk-17" "1.0.1"
    
    if [ $? -eq 0 ]; then
        echo "✅ library-data-streaming-commons-jdk-17 instalado correctamente"
    else
        echo "❌ Error al instalar library-data-streaming-commons-jdk-17"
        echo "   El producer no podrá compilar sin esta dependencia"
    fi
else
    echo "❌ No se encontró library-data-streaming-commons"
    echo "   No se puede continuar sin esta dependencia"
    exit 1
fi

# 3. Compilar library-core-secure-producer-jdk-17-sb-3 (depende de las anteriores)
echo ""
echo "🔍 Buscando library-core-secure-producer para Spring Boot 3..."
PRODUCER_DIR="$BASE_DIR/core-secure-producer-jdk-17-1.0.5"

if [ -d "$PRODUCER_DIR" ]; then
    # Compilar la versión existente e instalarla como sb-3 versión 1.0.0
    echo "⚠️  Usando versión Spring 5, instalando como library-core-secure-producer-jdk-17-sb-3:1.0.0..."
    compile_and_install "$PRODUCER_DIR" "library-core-secure-producer-jdk-17" "1.0.5" "library-core-secure-producer-jdk-17-sb-3" "1.0.0"
else
    echo "❌ No se encontró core-secure-producer-jdk-17"
fi

echo ""
echo "=========================================="
echo "✅ Proceso completado"
echo "=========================================="
echo ""
echo "💡 Verifica la instalación con:"
echo "   ./verificar_dependencias_maven.sh"
echo ""

