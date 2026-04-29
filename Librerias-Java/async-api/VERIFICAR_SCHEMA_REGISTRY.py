#!/usr/bin/env python3
"""
Script para verificar la conexión al Schema Registry
"""

import requests
import sys
import urllib3

# Deshabilitar warnings de SSL
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

SCHEMA_REGISTRY_URL_HTTP = "http://10.10.108.249:8081"
SCHEMA_REGISTRY_URL_HTTPS = "https://10.10.108.249:8081"
TIMEOUT = 5

def verificar_conexion():
    print("=" * 70)
    print("VERIFICANDO CONEXIÓN AL SCHEMA REGISTRY")
    print("=" * 70)
    print()
    print(f"URL HTTP: {SCHEMA_REGISTRY_URL_HTTP}")
    print(f"URL HTTPS: {SCHEMA_REGISTRY_URL_HTTPS}")
    print(f"Timeout: {TIMEOUT} segundos")
    print()
    
    exito = False
    
    # Test 1: Verificar conectividad básica con HTTP
    print("1. Verificando conectividad básica con HTTP...")
    try:
        response = requests.get(
            f"{SCHEMA_REGISTRY_URL_HTTP}/subjects",
            timeout=TIMEOUT,
            verify=False
        )
        print(f"   ✅ Conexión HTTP exitosa!")
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 200:
            print(f"   ✅ Schema Registry responde correctamente (HTTP)")
            try:
                subjects = response.json()
                print(f"   📋 Subjects encontrados: {len(subjects)}")
                if subjects:
                    print(f"   Primeros 5 subjects: {subjects[:5]}")
            except:
                print(f"   Respuesta: {response.text[:100]}")
            exito = True
        else:
            print(f"   ⚠️  Status code inesperado: {response.status_code}")
            print(f"   Respuesta: {response.text[:200]}")
    except requests.exceptions.ConnectTimeout:
        print(f"   ❌ Timeout HTTP: No se pudo conectar en {TIMEOUT} segundos")
    except requests.exceptions.ConnectionError as e:
        print(f"   ❌ Error de conexión HTTP: {e}")
    except Exception as e:
        print(f"   ❌ Error inesperado HTTP: {e}")
    
    # Test 2: Verificar conectividad básica con HTTPS
    print()
    print("2. Verificando conectividad básica con HTTPS...")
    try:
        response = requests.get(
            f"{SCHEMA_REGISTRY_URL_HTTPS}/subjects",
            timeout=TIMEOUT,
            verify=False
        )
        print(f"   ✅ Conexión HTTPS exitosa!")
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 200:
            print(f"   ✅ Schema Registry responde correctamente (HTTPS)")
            try:
                subjects = response.json()
                print(f"   📋 Subjects encontrados: {len(subjects)}")
                if subjects:
                    print(f"   Primeros 5 subjects: {subjects[:5]}")
            except:
                print(f"   Respuesta: {response.text[:100]}")
            exito = True
        else:
            print(f"   ⚠️  Status code inesperado: {response.status_code}")
            print(f"   Respuesta: {response.text[:200]}")
    except requests.exceptions.ConnectTimeout:
        print(f"   ❌ Timeout HTTPS: No se pudo conectar en {TIMEOUT} segundos")
        print(f"   💡 Posibles causas:")
        print(f"      - El servidor no está accesible desde esta red")
        print(f"      - Firewall bloqueando la conexión")
        print(f"      - El puerto 8081 no está abierto")
    except requests.exceptions.ConnectionError as e:
        print(f"   ❌ Error de conexión HTTPS: {e}")
        print(f"   💡 Posibles causas:")
        print(f"      - El servidor no está corriendo")
        print(f"      - La IP no es accesible desde esta red")
        print(f"      - Problemas de red/firewall")
    except Exception as e:
        print(f"   ❌ Error inesperado HTTPS: {e}")
    
    return exito
    
    print()
    
    # Test 2: Verificar endpoint específico
    print("2. Verificando endpoint /subjects/{subject}/versions...")
    try:
        # Intentar obtener versiones de un subject de prueba
        test_subject = "test-subject"
        response = requests.get(
            f"{SCHEMA_REGISTRY_URL}/subjects/{test_subject}/versions",
            timeout=TIMEOUT
        )
        if response.status_code == 404:
            print(f"   ✅ Endpoint funciona (subject no existe, pero el endpoint responde)")
        elif response.status_code == 200:
            print(f"   ✅ Endpoint funciona correctamente")
        else:
            print(f"   ⚠️  Status code: {response.status_code}")
    except Exception as e:
        print(f"   ⚠️  No se pudo verificar endpoint específico: {e}")
    
    print()
    print("=" * 70)
    return True

if __name__ == "__main__":
    exito = verificar_conexion()
    print()
    if exito:
        print("✅ Schema Registry está accesible")
        print()
        print("💡 Puedes usar el endpoint /generate-adapter con:")
        print("   - offline: false (para usar el Schema Registry)")
        print("   - offline: true (para evitar la conexión)")
    else:
        print("❌ Schema Registry NO está accesible")
        print()
        print("💡 Solución: Usa 'offline: true' en el request para evitar la conexión")
        print("   El servicio generará los esquemas desde el payloadOperacion")
    
    print()
    sys.exit(0 if exito else 1)

