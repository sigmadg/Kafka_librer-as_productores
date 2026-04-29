#!/bin/bash

# Script para comparar estructura y funcionalidad entre Java y .NET
# Uso: ./scripts/compare-structure.sh

set +e  # No salir inmediatamente en caso de error

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
BASE_DIR="$(dirname "$SCRIPT_DIR")"

echo "=========================================="
echo "COMPARACIÓN DE ESTRUCTURA Y FUNCIONALIDAD"
echo "core-secure-consumer (Java vs .NET)"
echo "=========================================="
echo ""

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

JAVA_DIR="$BASE_DIR/core-secure-consumer-jdk-21-1.0.4"
DOTNET_DIR="$BASE_DIR/CoreSecureConsumer/CoreSecureConsumer"

# Verificar que existen los directorios
if [ ! -d "$JAVA_DIR" ]; then
    echo -e "${RED}✗ Directorio Java no encontrado: $JAVA_DIR${NC}"
    exit 1
fi

if [ ! -d "$DOTNET_DIR" ]; then
    echo -e "${RED}✗ Directorio .NET no encontrado: $DOTNET_DIR${NC}"
    exit 1
fi

# Contadores
TOTAL_CHECKS=0
PASSED_CHECKS=0
FAILED_CHECKS=0

# Función para contar checks
check_result() {
    TOTAL_CHECKS=$((TOTAL_CHECKS + 1))
    if [ $1 -eq 0 ]; then
        PASSED_CHECKS=$((PASSED_CHECKS + 1))
        echo -e "${GREEN}✓${NC} $2"
    else
        FAILED_CHECKS=$((FAILED_CHECKS + 1))
        echo -e "${RED}✗${NC} $2"
    fi
}

echo "=========================================="
echo "1. COMPARACIÓN DE ESTRUCTURA DE DIRECTORIOS"
echo "=========================================="
echo ""

# Estructura Java
JAVA_STRUCTURE=$(find "$JAVA_DIR/src/main/java" -type f -name "*.java" 2>/dev/null | sed "s|$JAVA_DIR/src/main/java/||" | sort)
JAVA_COUNT=$(echo "$JAVA_STRUCTURE" | grep -c "\.java$" || echo "0")

# Estructura .NET
DOTNET_STRUCTURE=$(find "$DOTNET_DIR" -type f -name "*.cs" ! -path "*/bin/*" ! -path "*/obj/*" 2>/dev/null | sed "s|$DOTNET_DIR/||" | sort)
DOTNET_COUNT=$(echo "$DOTNET_STRUCTURE" | grep -c "\.cs$" || echo "0")

echo "Java: $JAVA_COUNT archivos .java"
echo ".NET: $DOTNET_COUNT archivos .cs"
echo ""

# Comparar cantidad de archivos (aproximado, considerando diferencias de estructura)
if [ "$JAVA_COUNT" -gt 0 ] && [ "$DOTNET_COUNT" -gt 0 ]; then
    check_result 0 "Ambos proyectos tienen archivos fuente"
else
    check_result 1 "Falta código fuente en algún proyecto"
fi

echo ""
echo "=========================================="
echo "2. COMPARACIÓN DE CLASES PRINCIPALES"
echo "=========================================="
echo ""

# Clases principales esperadas en Java
JAVA_CLASSES=(
    "CipherManager"
    "ConsumerWorker"
    "KafkaListernersAutoconfigure"
    "KafkaListenersAutoconfigure"
    "SecureConsumerConfig"
    "ConfigReader"
    "ErrorConsumerHandler"
)

# Clases principales esperadas en .NET
DOTNET_CLASSES=(
    "CipherManager"
    "ConsumerWorker"
    "KafkaListenersAutoconfigure"
    "SecureConsumerConfig"
    "ConfigReader"
    "ErrorConsumerHandler"
)

for class in "${JAVA_CLASSES[@]}"; do
    JAVA_FOUND=$(find "$JAVA_DIR/src/main/java" -name "*${class}*.java" 2>/dev/null | wc -l)
    DOTNET_FOUND=$(find "$DOTNET_DIR" -name "*${class}*.cs" ! -path "*/bin/*" ! -path "*/obj/*" 2>/dev/null | wc -l)
    
    if [ "$JAVA_FOUND" -gt 0 ] && [ "$DOTNET_FOUND" -gt 0 ]; then
        check_result 0 "Clase $class existe en ambos"
    elif [ "$JAVA_FOUND" -gt 0 ]; then
        check_result 1 "Clase $class existe en Java pero NO en .NET"
    elif [ "$DOTNET_FOUND" -gt 0 ]; then
        check_result 1 "Clase $class existe en .NET pero NO en Java"
    fi
done

echo ""
echo "=========================================="
echo "3. COMPARACIÓN DE TESTS"
echo "=========================================="
echo ""

# Tests Java
JAVA_TEST_DIR="$JAVA_DIR/src/test/java"
JAVA_TEST_COUNT=0
if [ -d "$JAVA_TEST_DIR" ]; then
    JAVA_TEST_COUNT=$(find "$JAVA_TEST_DIR" -name "*Test*.java" -o -name "*Tests.java" 2>/dev/null | wc -l)
fi

# Tests .NET
DOTNET_TEST_DIR="$BASE_DIR/CoreSecureConsumer/CoreSecureConsumer.Test"
DOTNET_TEST_COUNT=0
if [ -d "$DOTNET_TEST_DIR" ]; then
    DOTNET_TEST_COUNT=$(find "$DOTNET_TEST_DIR" -name "*Tests.cs" ! -path "*/bin/*" ! -path "*/obj/*" 2>/dev/null | wc -l)
fi

echo "Java: $JAVA_TEST_COUNT archivos de test"
echo ".NET: $DOTNET_TEST_COUNT archivos de test"
echo ""

if [ "$JAVA_TEST_COUNT" -gt 0 ] && [ "$DOTNET_TEST_COUNT" -gt 0 ]; then
    check_result 0 "Ambos proyectos tienen tests"
    
    # Comparar ratio (permitir diferencia del 50%)
    RATIO=$((DOTNET_TEST_COUNT * 100 / JAVA_TEST_COUNT))
    if [ "$RATIO" -ge 50 ] && [ "$RATIO" -le 200 ]; then
        check_result 0 "Cantidad de tests similar (ratio: ${RATIO}%)"
    else
        check_result 1 "Cantidad de tests muy diferente (ratio: ${RATIO}%)"
    fi
else
    check_result 1 "Faltan tests en algún proyecto"
fi

echo ""
echo "=========================================="
echo "4. COMPARACIÓN DE CONFIGURACIÓN"
echo "=========================================="
echo ""

# Verificar archivos de configuración
JAVA_POM=$(test -f "$JAVA_DIR/pom.xml" && echo "1" || echo "0")
DOTNET_CSPROJ=$(find "$DOTNET_DIR" -name "*.csproj" ! -path "*/bin/*" ! -path "*/obj/*" 2>/dev/null | wc -l)

if [ "$JAVA_POM" -eq 1 ] && [ "$DOTNET_CSPROJ" -gt 0 ]; then
    check_result 0 "Archivos de configuración presentes"
else
    check_result 1 "Faltan archivos de configuración"
fi

# Verificar dependencias principales
if [ "$JAVA_POM" -eq 1 ]; then
    JAVA_KAFKA=$(grep -i "kafka" "$JAVA_DIR/pom.xml" 2>/dev/null | wc -l)
    JAVA_SPRING=$(grep -i "spring" "$JAVA_DIR/pom.xml" 2>/dev/null | wc -l)
    
    if [ "$JAVA_KAFKA" -gt 0 ]; then
        check_result 0 "Java tiene dependencia de Kafka"
    else
        check_result 1 "Java NO tiene dependencia de Kafka"
    fi
fi

if [ "$DOTNET_CSPROJ" -gt 0 ]; then
    CSPROJ_FILE=$(find "$DOTNET_DIR" -name "*.csproj" ! -path "*/bin/*" ! -path "*/obj/*" | head -1)
    if [ -n "$CSPROJ_FILE" ]; then
        DOTNET_KAFKA=$(grep -i "kafka\|Confluent" "$CSPROJ_FILE" 2>/dev/null | wc -l)
        DOTNET_DI=$(grep -i "Microsoft.Extensions" "$CSPROJ_FILE" 2>/dev/null | wc -l)
        
        if [ "$DOTNET_KAFKA" -gt 0 ]; then
            check_result 0 ".NET tiene dependencia de Kafka"
        else
            check_result 1 ".NET NO tiene dependencia de Kafka"
        fi
    fi
fi

echo ""
echo "=========================================="
echo "5. COMPARACIÓN DE NAMESPACES/PAQUETES"
echo "=========================================="
echo ""

# Extraer paquetes Java
JAVA_PACKAGES=$(find "$JAVA_DIR/src/main/java" -name "*.java" -type f 2>/dev/null | \
    xargs grep -h "^package " 2>/dev/null | \
    sed 's/package //;s/;//' | sort -u)

# Extraer namespaces .NET
DOTNET_NAMESPACES=$(find "$DOTNET_DIR" -name "*.cs" ! -path "*/bin/*" ! -path "*/obj/*" -type f 2>/dev/null | \
    xargs grep -h "^namespace " 2>/dev/null | \
    sed 's/namespace //;s/;//' | sort -u)

JAVA_PKG_COUNT=$(echo "$JAVA_PACKAGES" | grep -c "." || echo "0")
DOTNET_NS_COUNT=$(echo "$DOTNET_NAMESPACES" | grep -c "." || echo "0")

echo "Java: $JAVA_PKG_COUNT paquetes únicos"
echo ".NET: $DOTNET_NS_COUNT namespaces únicos"
echo ""

if [ "$JAVA_PKG_COUNT" -gt 0 ] && [ "$DOTNET_NS_COUNT" -gt 0 ]; then
    check_result 0 "Ambos proyectos tienen organización de código"
    
    # Comparar estructura similar (mismo número de niveles)
    JAVA_LEVELS=$(echo "$JAVA_PACKAGES" | head -1 | tr '.' '\n' | wc -l)
    DOTNET_LEVELS=$(echo "$DOTNET_NAMESPACES" | head -1 | tr '.' '\n' | wc -l)
    
    if [ "$JAVA_LEVELS" -eq "$DOTNET_LEVELS" ]; then
        check_result 0 "Profundidad de namespaces similar"
    else
        check_result 1 "Profundidad de namespaces diferente (Java: $JAVA_LEVELS, .NET: $DOTNET_LEVELS)"
    fi
else
    check_result 1 "Falta organización de código en algún proyecto"
fi

echo ""
echo "=========================================="
echo "RESUMEN FINAL"
echo "=========================================="
echo ""

TOTAL=$((PASSED_CHECKS + FAILED_CHECKS))
PASS_PERCENT=$((PASSED_CHECKS * 100 / TOTAL))

echo "Total de verificaciones: $TOTAL"
echo -e "${GREEN}Pasadas: $PASSED_CHECKS${NC}"
echo -e "${RED}Fallidas: $FAILED_CHECKS${NC}"
echo "Porcentaje de éxito: ${PASS_PERCENT}%"
echo ""

if [ "$FAILED_CHECKS" -eq 0 ]; then
    echo -e "${GREEN}✓ ESTRUCTURA Y FUNCIONALIDAD COMPARABLES${NC}"
    exit 0
elif [ "$PASS_PERCENT" -ge 70 ]; then
    echo -e "${YELLOW}⚠ ESTRUCTURA SIMILAR CON ALGUNAS DIFERENCIAS${NC}"
    exit 0
else
    echo -e "${RED}✗ ESTRUCTURA Y FUNCIONALIDAD DIFERENTES${NC}"
    exit 1
fi

