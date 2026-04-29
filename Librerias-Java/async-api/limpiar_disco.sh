#!/bin/bash
# Script para encontrar y limpiar archivos temporales, basura y cachés en Linux

echo "=========================================="
echo "  Limpiador de Disco - Análisis y Limpieza"
echo "=========================================="
echo ""

# Colores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para mostrar tamaño en formato legible
show_size() {
    if [ -d "$1" ] || [ -f "$1" ]; then
        du -sh "$1" 2>/dev/null | awk '{print $1}'
    else
        echo "0"
    fi
}

# Función para calcular total
calculate_total() {
    local total=0
    for size in "$@"; do
        if [[ $size =~ ^[0-9]+(\.[0-9]+)?[KMGT]?$ ]]; then
            # Convertir a bytes aproximados para cálculo
            local num=$(echo $size | sed 's/[KMGT]//')
            local unit=$(echo $size | sed 's/[0-9.]//')
            case $unit in
                K) total=$((total + ${num%.*} * 1024)) ;;
                M) total=$((total + ${num%.*} * 1024 * 1024)) ;;
                G) total=$((total + ${num%.*} * 1024 * 1024 * 1024)) ;;
                T) total=$((total + ${num%.*} * 1024 * 1024 * 1024 * 1024)) ;;
                *) total=$((total + ${num%.*})) ;;
            esac
        fi
    done
    echo $total
}

echo "📊 ANÁLISIS DE ESPACIO EN DISCO"
echo "=========================================="
df -h / | tail -1 | awk '{printf "Disco principal: %s usado de %s (%s)\n", $3, $2, $5}'
echo ""

echo "🔍 BUSCANDO ARCHIVOS TEMPORALES Y BASURA..."
echo "=========================================="
echo ""

# Variables para almacenar tamaños
PAPELERA_SIZE=$(show_size ~/.local/share/Trash)
CACHE_SIZE=$(show_size ~/.cache)
CACHE_CHROME=$(show_size ~/.cache/google-chrome)
CACHE_GOOGLE=$(show_size ~/.cache/Google)
CACHE_PIP=$(show_size ~/.cache/pip)
CACHE_CYPRESS=$(show_size ~/.cache/Cypress)
CACHE_JETBRAINS=$(show_size ~/.cache/JetBrains)
CACHE_PNPM=$(show_size ~/.cache/pnpm)
CACHE_HF=$(show_size ~/.cache/huggingface)
NPM_CACHE=$(show_size ~/.npm)
GRADLE_CACHE=$(show_size ~/.gradle)
M2_CACHE=$(show_size ~/.m2)
APT_CACHE=$(show_size /var/cache/apt)
JOURNAL_SIZE=$(journalctl --disk-usage 2>/dev/null | awk '{print $1}')
PYCACHE_COUNT=$(find ~ -type d -name "__pycache__" 2>/dev/null | wc -l)

echo "📁 ARCHIVOS ENCONTRADOS:"
echo "----------------------------------------"
printf "${YELLOW}1. Papelera (Trash):${NC}        %s\n" "$PAPELERA_SIZE"
printf "${YELLOW}2. Caché del usuario:${NC}      %s\n" "$CACHE_SIZE"
printf "   - Google Chrome:        %s\n" "$CACHE_CHROME"
printf "   - Google (otros):       %s\n" "$CACHE_GOOGLE"
printf "   - pip (Python):         %s\n" "$CACHE_PIP"
printf "   - Cypress:              %s\n" "$CACHE_CYPRESS"
printf "   - JetBrains:            %s\n" "$CACHE_JETBRAINS"
printf "   - pnpm:                 %s\n" "$CACHE_PNPM"
printf "   - HuggingFace:          %s\n" "$CACHE_HF"
printf "${YELLOW}3. Caché npm:${NC}               %s\n" "$NPM_CACHE"
printf "${YELLOW}4. Caché Gradle:${NC}            %s\n" "$GRADLE_CACHE"
printf "${YELLOW}5. Caché Maven (.m2):${NC}       %s\n" "$M2_CACHE"
printf "${YELLOW}6. Caché APT (paquetes):${NC}   %s\n" "$APT_CACHE"
printf "${YELLOW}7. Logs del sistema:${NC}       %s\n" "$JOURNAL_SIZE"
printf "${YELLOW}8. Archivos __pycache__:${NC}   %d directorios encontrados\n" "$PYCACHE_COUNT"
echo ""

# Calcular total aproximado
echo "=========================================="
echo "💾 ESPACIO QUE SE PUEDE LIBERAR (aproximado):"
echo "=========================================="
echo ""

# Función de limpieza
clean_item() {
    local name=$1
    local path=$2
    local size=$(show_size "$path")
    
    if [ -d "$path" ] || [ -f "$path" ]; then
        echo "🗑️  Limpiando: $name ($size)..."
        rm -rf "$path" 2>/dev/null
        if [ $? -eq 0 ]; then
            echo "   ✅ Limpiado exitosamente"
            return 0
        else
            echo "   ❌ Error al limpiar (puede requerir sudo)"
            return 1
        fi
    else
        echo "   ⚠️  No encontrado o ya eliminado"
        return 1
    fi
}

# Menú interactivo
show_menu() {
    echo ""
    echo "=========================================="
    echo "  OPCIONES DE LIMPIEZA"
    echo "=========================================="
    echo ""
    echo "1. Limpiar Papelera (Trash) - $PAPELERA_SIZE"
    echo "2. Limpiar Caché de Google Chrome - $CACHE_CHROME"
    echo "3. Limpiar Caché de pip (Python) - $CACHE_PIP"
    echo "4. Limpiar Caché de Cypress - $CACHE_CYPRESS"
    echo "5. Limpiar Caché de JetBrains - $CACHE_JETBRAINS"
    echo "6. Limpiar Caché de pnpm - $CACHE_PNPM"
    echo "7. Limpiar Caché de HuggingFace - $CACHE_HF"
    echo "8. Limpiar Caché de npm - $NPM_CACHE"
    echo "9. Limpiar Caché de Gradle - $GRADLE_CACHE"
    echo "10. Limpiar Caché de Maven (.m2) - $M2_CACHE"
    echo "11. Limpiar Caché de APT (requiere sudo) - $APT_CACHE"
    echo "12. Limpiar Logs del Sistema (requiere sudo) - $JOURNAL_SIZE"
    echo "13. Limpiar todos los __pycache__"
    echo "14. Limpiar TODO lo anterior (excepto sudo)"
    echo "15. Ver uso de disco después de limpieza"
    echo "0. Salir"
    echo ""
}

# Limpieza completa (sin sudo)
clean_all_safe() {
    echo ""
    echo "🧹 Limpiando todos los archivos seguros..."
    echo "=========================================="
    
    clean_item "Papelera" ~/.local/share/Trash/*
    clean_item "Caché Chrome" ~/.cache/google-chrome
    clean_item "Caché Google" ~/.cache/Google
    clean_item "Caché pip" ~/.cache/pip
    clean_item "Caché Cypress" ~/.cache/Cypress
    clean_item "Caché JetBrains" ~/.cache/JetBrains
    clean_item "Caché pnpm" ~/.cache/pnpm
    clean_item "Caché HuggingFace" ~/.cache/huggingface
    clean_item "Caché npm" ~/.npm
    clean_item "Caché Gradle" ~/.gradle
    clean_item "Caché Maven" ~/.m2
    
    echo ""
    echo "🔍 Buscando y eliminando __pycache__..."
    find ~ -type d -name "__pycache__" -exec rm -rf {} + 2>/dev/null
    find ~ -type f -name "*.pyc" -delete 2>/dev/null
    echo "   ✅ Archivos Python temporales eliminados"
    
    echo ""
    echo "✅ Limpieza completa!"
}

# Mostrar menú
show_menu

read -p "Selecciona una opción (0-15): " option

case $option in
    1)
        clean_item "Papelera" ~/.local/share/Trash/*
        ;;
    2)
        clean_item "Caché Chrome" ~/.cache/google-chrome
        ;;
    3)
        clean_item "Caché pip" ~/.cache/pip
        ;;
    4)
        clean_item "Caché Cypress" ~/.cache/Cypress
        ;;
    5)
        clean_item "Caché JetBrains" ~/.cache/JetBrains
        ;;
    6)
        clean_item "Caché pnpm" ~/.cache/pnpm
        ;;
    7)
        clean_item "Caché HuggingFace" ~/.cache/huggingface
        ;;
    8)
        clean_item "Caché npm" ~/.npm
        ;;
    9)
        clean_item "Caché Gradle" ~/.gradle
        ;;
    10)
        clean_item "Caché Maven" ~/.m2
        ;;
    11)
        echo "🗑️  Limpiando caché de APT (requiere sudo)..."
        sudo apt-get clean
        sudo apt-get autoclean
        sudo apt-get autoremove -y
        ;;
    12)
        echo "🗑️  Limpiando logs del sistema (requiere sudo)..."
        echo "   Manteniendo solo los últimos 3 días..."
        sudo journalctl --vacuum-time=3d
        ;;
    13)
        echo "🔍 Buscando y eliminando __pycache__..."
        find ~ -type d -name "__pycache__" -exec rm -rf {} + 2>/dev/null
        find ~ -type f -name "*.pyc" -delete 2>/dev/null
        echo "   ✅ Archivos Python temporales eliminados"
        ;;
    14)
        clean_all_safe
        ;;
    15)
        echo ""
        echo "📊 Estado actual del disco:"
        df -h / | tail -1
        ;;
    0)
        echo "Saliendo..."
        exit 0
        ;;
    *)
        echo "Opción inválida"
        exit 1
        ;;
esac

echo ""
echo "=========================================="
echo "📊 Estado final del disco:"
df -h / | tail -1
echo "=========================================="

