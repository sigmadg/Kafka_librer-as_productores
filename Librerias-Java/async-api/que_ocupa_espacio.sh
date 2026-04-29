#!/bin/bash
# Script para identificar qué está ocupando más espacio en el disco

echo "=========================================="
echo "  ¿Qué está ocupando espacio en tu disco?"
echo "=========================================="
echo ""

# Función para mostrar top N directorios
show_top_dirs() {
    local path=$1
    local depth=$2
    local top=$3
    local title=$4
    
    echo "📁 $title"
    echo "----------------------------------------"
    if [ -d "$path" ]; then
        du -h --max-depth=$depth "$path" 2>/dev/null | sort -hr | head -$top | awk '{printf "  %-50s %s\n", substr($2,1,50), $1}'
    else
        echo "  No encontrado"
    fi
    echo ""
}

# Uso general del disco
echo "💾 USO GENERAL DEL DISCO:"
echo "=========================================="
df -h | grep -E "^/dev|S.ficheros" | head -2
echo ""

# Top 20 directorios en HOME
echo "📊 TOP 20 DIRECTORIOS MÁS GRANDES EN TU HOME:"
echo "=========================================="
du -sh ~/* 2>/dev/null | sort -hr | head -20 | awk '{printf "  %-60s %s\n", substr($2,1,60), $1}'
echo ""

# Análisis específico de directorios grandes
if [ -d ~/Documentos ]; then
    echo "📂 ANÁLISIS DETALLADO: Documentos"
    echo "----------------------------------------"
    du -sh ~/Documentos/* 2>/dev/null | sort -hr | head -10 | awk '{printf "  %-60s %s\n", substr($2,1,60), $1}'
    echo ""
fi

# Cachés y temporales
echo "🗑️  ARCHIVOS TEMPORALES Y CACHÉS:"
echo "=========================================="
echo "Papelera:"
du -sh ~/.local/share/Trash 2>/dev/null || echo "  Vacía"
echo ""

echo "Cachés principales:"
du -sh ~/.cache ~/.npm ~/.gradle ~/.m2 ~/.local/share 2>/dev/null | sort -hr | awk '{printf "  %-60s %s\n", substr($2,1,60), $1}'
echo ""

# Archivos grandes individuales
echo "📄 ARCHIVOS GRANDES (>100MB):"
echo "=========================================="
find ~ -type f -size +100M 2>/dev/null -exec du -h {} \; | sort -hr | head -15 | awk '{printf "  %-60s %s\n", substr($2,1,60), $1}'
echo ""

# Por tipo de archivo
echo "📦 ARCHIVOS POR TIPO (top 10 tipos más grandes):"
echo "=========================================="
find ~ -type f 2>/dev/null -exec du -h {} \; | awk '{
    ext = tolower($2)
    gsub(/.*\./, "", ext)
    if (ext == "" || length(ext) > 10) ext = "sin-extension"
    size[ext] += $1
    count[ext]++
}
END {
    for (e in size) {
        printf "  %-20s %8s archivos\n", e, count[e]
    }
}' | sort -k2 -nr | head -10
echo ""

# Resumen de espacio recuperable
echo "💡 RESUMEN DE ESPACIO RECUPERABLE:"
echo "=========================================="
TOTAL=0

PAPELERA=$(du -sb ~/.local/share/Trash 2>/dev/null | awk '{print $1}')
[ -n "$PAPELERA" ] && TOTAL=$((TOTAL + PAPELERA)) && echo "  Papelera: $(du -sh ~/.local/share/Trash 2>/dev/null | awk '{print $1}')"

CACHE=$(du -sb ~/.cache 2>/dev/null | awk '{print $1}')
[ -n "$CACHE" ] && TOTAL=$((TOTAL + CACHE)) && echo "  Caché: $(du -sh ~/.cache 2>/dev/null | awk '{print $1}')"

GRADLE=$(du -sb ~/.gradle 2>/dev/null | awk '{print $1}')
[ -n "$GRADLE" ] && TOTAL=$((TOTAL + GRADLE)) && echo "  Gradle: $(du -sh ~/.gradle 2>/dev/null | awk '{print $1}')"

NPM=$(du -sb ~/.npm 2>/dev/null | awk '{print $1}')
[ -n "$NPM" ] && TOTAL=$((TOTAL + NPM)) && echo "  npm: $(du -sh ~/.npm 2>/dev/null | awk '{print $1}')"

echo ""
echo "  Total aproximado recuperable: ~$(du -sh ~/.local/share/Trash ~/.cache ~/.gradle ~/.npm 2>/dev/null | awk '{sum+=$1} END {print sum}')"
echo ""

echo "=========================================="
echo "💡 Comandos útiles:"
echo "=========================================="
echo "  Ver top 10 directorios:     du -sh ~/* | sort -hr | head -10"
echo "  Ver archivos >1GB:          find ~ -type f -size +1G -exec du -h {} \; | sort -hr"
echo "  Ver uso por tipo archivo:   find ~ -type f -name '*.ext' -exec du -ch {} + | tail -1"
echo "  Limpiar:                    ./limpiar_disco.sh"
echo "=========================================="

