#!/bin/bash
# Script para probar el consumer brevemente y capturar errores iniciales

cd /home/sigmadg/Documentos/librerias/proyecto-prueba-consumer/ProyectoPruebaConsumer

echo "=== PROBANDO CONSUMER ==="
echo ""
echo "Ejecutando consumer por 15 segundos para capturar errores iniciales..."
echo ""

timeout 15 dotnet run 2>&1 | head -50 || true

echo ""
echo "=== FIN DE PRUEBA ==="

