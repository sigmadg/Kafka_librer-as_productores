#!/bin/bash

# Script maestro para probar ambas librerías (Java y .NET)
# Uso: ./scripts/test-both.sh

set +e  # No salir inmediatamente en caso de error para mejor diagnóstico

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
BASE_DIR="$(dirname "$SCRIPT_DIR")"

echo "=========================================="
echo "PRUEBA DE AMBAS LIBRERÍAS"
echo "core-secure-consumer"
echo "=========================================="
echo ""

# Colores para output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

JAVA_PASSED=false
DOTNET_PASSED=false

# Probar librería Java
echo "=========================================="
echo "1. PROBANDO LIBRERÍA JAVA"
echo "core-secure-consumer-jdk-21-1.0.4"
echo "=========================================="
echo ""

if [ -d "$BASE_DIR/core-secure-consumer-jdk-21-1.0.4" ]; then
    cd "$BASE_DIR/core-secure-consumer-jdk-21-1.0.4"
    if ./scripts/test-manual.sh; then
        echo -e "${GREEN}✓ Librería Java: PRUEBA EXITOSA${NC}"
        JAVA_PASSED=true
    else
        echo -e "${RED}✗ Librería Java: PRUEBA FALLIDA${NC}"
    fi
else
    echo -e "${YELLOW}⚠ Directorio de librería Java no encontrado${NC}"
    echo "   Buscado en: $BASE_DIR/core-secure-consumer-jdk-21-1.0.4"
fi

echo ""
echo "=========================================="
echo "2. PROBANDO LIBRERÍA .NET"
echo "CoreSecureConsumer"
echo "=========================================="
echo ""

# Intentar primero con la nueva estructura CoreSecureConsumer
if [ -d "$BASE_DIR/CoreSecureConsumer" ]; then
    cd "$BASE_DIR/CoreSecureConsumer"
    if ./scripts/test-manual.sh; then
        echo -e "${GREEN}✓ Librería .NET: PRUEBA EXITOSA${NC}"
        DOTNET_PASSED=true
    else
        echo -e "${RED}✗ Librería .NET: PRUEBA FALLIDA${NC}"
    fi
elif [ -d "$BASE_DIR/core-secure-consumer-net-21-1.0.4" ]; then
    # Fallback a la estructura antigua si existe
    cd "$BASE_DIR/core-secure-consumer-net-21-1.0.4"
    if ./scripts/test-manual.sh; then
        echo -e "${GREEN}✓ Librería .NET: PRUEBA EXITOSA${NC}"
        DOTNET_PASSED=true
    else
        echo -e "${RED}✗ Librería .NET: PRUEBA FALLIDA${NC}"
    fi
else
    echo -e "${YELLOW}⚠ Directorio de librería .NET no encontrado${NC}"
    echo "   Buscado en: $BASE_DIR/CoreSecureConsumer"
    echo "   Buscado en: $BASE_DIR/core-secure-consumer-net-21-1.0.4"
fi

echo ""
echo "=========================================="
echo "RESUMEN FINAL"
echo "=========================================="
echo ""

if [ "$JAVA_PASSED" = true ]; then
    echo -e "${GREEN}✓ Java: PASÓ${NC}"
else
    echo -e "${RED}✗ Java: FALLÓ${NC}"
fi

if [ "$DOTNET_PASSED" = true ]; then
    echo -e "${GREEN}✓ .NET: PASÓ${NC}"
else
    echo -e "${RED}✗ .NET: FALLÓ${NC}"
fi

echo ""

if [ "$JAVA_PASSED" = true ] && [ "$DOTNET_PASSED" = true ]; then
    echo -e "${GREEN}✓ TODAS LAS PRUEBAS PASARON EXITOSAMENTE${NC}"
    exit 0
elif [ "$JAVA_PASSED" = true ] || [ "$DOTNET_PASSED" = true ]; then
    echo -e "${YELLOW}⚠ ALGUNAS PRUEBAS FALLARON${NC}"
    exit 1
else
    echo -e "${RED}✗ TODAS LAS PRUEBAS FALLARON${NC}"
    exit 1
fi

