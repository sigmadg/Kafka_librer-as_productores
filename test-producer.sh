#!/bin/bash
# Script para probar el producer brevemente y capturar errores iniciales

cd /home/sigmadg/Documentos/librerias/proyecto-prueba-producer/ProyectoPruebaProducer

echo "=== PROBANDO PRODUCER ==="
echo ""
echo "Ejecutando producer por 15 segundos para capturar errores iniciales..."
echo ""

timeout 15 dotnet run 2>&1 | head -50 || true

echo ""
echo "=== FIN DE PRUEBA ==="

