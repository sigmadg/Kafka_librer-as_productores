#!/usr/bin/env python3
"""
Script para diagnosticar por qué no se generó el proyecto
"""

import os
import json

# Datos del request
unidad = "CREDITO"
dominio = "BALANCES-GLOBALES"
tipo_async_api = "producer"

# Calcular nombres
unit = unidad.lower().replace(" ", "-")
domain = dominio.lower().replace(" ", "-")
library_name = f"library-{tipo_async_api}-{unit}-{domain}"

print("=" * 80)
print("DIAGNÓSTICO: ¿Por qué no se generó el proyecto?")
print("=" * 80)
print()

print(f"1. NOMBRES CALCULADOS")
print("-" * 80)
print(f"   unidad original: {unidad}")
print(f"   dominio original: {dominio}")
print(f"   unit procesado: {unit}")
print(f"   domain procesado: {domain}")
print(f"   Nombre del proyecto esperado: {library_name}")
print()

print(f"2. VERIFICACIÓN DE DIRECTORIOS")
print("-" * 80)

# Verificar directorio output
output_dir = "output"
if os.path.exists(output_dir):
    print(f"   ✅ Directorio 'output' existe: {os.path.abspath(output_dir)}")
    
    # Listar contenido
    contenido = os.listdir(output_dir)
    print(f"   📁 Contenido de output/:")
    for item in contenido:
        item_path = os.path.join(output_dir, item)
        if os.path.isdir(item_path):
            print(f"      📂 {item}/")
        else:
            print(f"      📄 {item}")
    
    # Buscar proyectos similares
    proyectos = [item for item in contenido if os.path.isdir(os.path.join(output_dir, item)) and "library-" in item]
    if proyectos:
        print()
        print(f"   📋 Proyectos existentes:")
        for proyecto in proyectos:
            print(f"      - {proyecto}")
            # Verificar si tiene target
            target_dir = os.path.join(output_dir, proyecto, "target")
            if os.path.exists(target_dir):
                jars = [f for f in os.listdir(target_dir) if f.endswith('.jar')]
                print(f"        ✅ Tiene target/ con {len(jars)} JAR(s)")
            else:
                print(f"        ❌ No tiene target/ (no compilado)")
else:
    print(f"   ❌ Directorio 'output' NO existe")
    print(f"   💡 Crear: mkdir -p output")

print()

print(f"3. VERIFICACIÓN DEL PROYECTO ESPERADO")
print("-" * 80)
expected_path = os.path.join(output_dir, library_name)
if os.path.exists(expected_path):
    print(f"   ✅ El proyecto existe: {expected_path}")
    
    # Verificar estructura
    estructura_esperada = [
        "pom.xml",
        "src/main/java",
        "src/main/resources"
    ]
    
    print(f"   📁 Estructura del proyecto:")
    for item in estructura_esperada:
        item_path = os.path.join(expected_path, item)
        if os.path.exists(item_path):
            print(f"      ✅ {item}")
        else:
            print(f"      ❌ {item} (FALTANTE)")
    
    # Verificar target
    target_dir = os.path.join(expected_path, "target")
    if os.path.exists(target_dir):
        jars = [f for f in os.listdir(target_dir) if f.endswith('.jar')]
        if jars:
            print(f"      ✅ target/ existe con {len(jars)} JAR(s)")
            for jar in jars:
                print(f"         - {jar}")
        else:
            print(f"      ⚠️  target/ existe pero no tiene JARs")
    else:
        print(f"      ❌ target/ NO existe (no compilado)")
else:
    print(f"   ❌ El proyecto NO existe: {expected_path}")
    print()
    print(f"   💡 POSIBLES CAUSAS:")
    print(f"      1. El endpoint /generate-adapter falló antes de generar el proyecto")
    print(f"      2. Hubo un error en la generación del proyecto")
    print(f"      3. El proyecto se generó en otra ubicación")
    print(f"      4. Hubo un error de permisos al crear el directorio")

print()

print(f"4. VERIFICACIÓN DE CONFIGURACIÓN")
print("-" * 80)

# Verificar config.yml
config_path = "src/resources/config.yml"
if os.path.exists(config_path):
    print(f"   ✅ Archivo de configuración existe: {config_path}")
    
    # Intentar leer la configuración de output
    try:
        import yaml
        with open(config_path, 'r') as f:
            config = yaml.safe_load(f)
            output_config = config.get('folders', {}).get('output', 'No configurado')
            print(f"   📁 folders.output: {output_config}")
    except Exception as e:
        print(f"   ⚠️  No se pudo leer la configuración: {e}")
else:
    print(f"   ❌ Archivo de configuración NO existe: {config_path}")

print()

print("=" * 80)
print("RECOMENDACIONES")
print("=" * 80)
print()
print("1. Revisa los logs de la aplicación para ver el error específico")
print("2. Verifica que el endpoint /generate-adapter se ejecutó correctamente")
print("3. Si el proyecto no se generó, el error probablemente ocurrió antes de la generación")
print("4. Verifica permisos de escritura en el directorio 'output'")
print()
print("Para ver los logs en tiempo real:")
print("  tail -f logs/app.log  # o donde estén los logs")
print()

