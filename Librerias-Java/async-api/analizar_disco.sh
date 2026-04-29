#!/bin/bash
# Script para analizar el uso del disco sin modificar nada

echo "=========================================="
echo "  Análisis de Uso de Disco"
echo "=========================================="
echo ""

echo "📊 USO GENERAL DEL DISCO:"
echo "=========================================="
df -h
echo ""

echo "📁 DIRECTORIOS MÁS GRANDES EN TU HOME:"
echo "=========================================="
du -sh ~/* 2>/dev/null | sort -hr | head -20
echo ""

echo "🗑️  ARCHIVOS TEMPORALES Y BASURA:"
echo "=========================================="
echo "Papelera (Trash):"
du -sh ~/.local/share/Trash 2>/dev/null || echo "  0 (vacía)"
echo ""

echo "Cachés del usuario:"
du -sh ~/.cache 2>/dev/null || echo "  0"
du -sh ~/.cache/* 2>/dev/null | sort -hr | head -10
echo ""

echo "Cachés de desarrollo:"
du -sh ~/.npm ~/.yarn ~/.gradle ~/.m2 2>/dev/null | grep -v "^0"
echo ""

echo "Logs del sistema:"
journalctl --disk-usage 2>/dev/null || echo "  No disponible"
echo ""

echo "Caché del sistema (APT):"
sudo du -sh /var/cache/apt 2>/dev/null || echo "  Requiere sudo"
echo ""

echo "🔍 ARCHIVOS TEMPORALES ENCONTRADOS:"
echo "=========================================="
echo "Archivos .tmp, .temp, .log:"
find ~ -type f \( -name "*.tmp" -o -name "*.temp" -o -name "*.log" -o -name "*~" \) 2>/dev/null | wc -l
echo "  archivos encontrados"
echo ""

echo "Directorios __pycache__:"
find ~ -type d -name "__pycache__" 2>/dev/null | wc -l
echo "  directorios encontrados"
echo ""

echo "Archivos .pyc:"
find ~ -type f -name "*.pyc" 2>/dev/null | wc -l
echo "  archivos encontrados"
echo ""

echo "=========================================="
echo "💡 Para limpiar estos archivos, ejecuta:"
echo "   ./limpiar_disco.sh"
echo "=========================================="

