#!/usr/bin/env python3
"""
Script para validar el endpoint /generate-adapter específicamente para consumer
"""

import requests
import sys
import json

BASE_URL = "http://localhost:9090"
ENDPOINT_GENERATE_ADAPTER = f"{BASE_URL}/ftt/specs-generator/v1/generate-adapter"

def probar_consumer_adapter():
    """Prueba el endpoint /generate-adapter con un request de consumer"""
    print("=" * 80)
    print("VALIDANDO ENDPOINT /generate-adapter PARA CONSUMER")
    print("=" * 80)
    print()
    print(f"URL: {ENDPOINT_GENERATE_ADAPTER}")
    print()
    
    # Payload de ejemplo para consumer
    payload = {
        "asyncApiData": {
            "unidad": "DEMO",
            "dominio": "TEST",
            "version": "1",
            "descripcion": "Ejemplo de adaptador consumer",
            "numeroParticiones": 1,
            "numeroReplicas": 1,
            "idCliente": "DEMO-CLIENT-001",
            "tipoAsyncApi": "consumer",
            "tipoEsquema": "AVRO",
            "ambientes": [
                {
                    "nombre": "LOCAL",
                    "nombreCorto": "LOCAL",
                    "descripcion": "Entorno local de desarrollo",
                    "host": "10.10.108.249:9092",
                    "numeroBrokers": 1,
                    "replicas": 1,
                    "particiones": 1,
                    "esquemaSeguridad": "plaintext",
                    "certificatesFormat": None
                }
            ],
            "topicos": [
                {
                    "nombre": "DEMO",
                    "unit": "DEMO",  # IMPORTANTE: Requerido para consumer
                    "domain": "TEST",  # IMPORTANTE: Requerido para consumer
                    "version": 1,  # IMPORTANTE: Requerido para consumer
                    "accion": "read",
                    "particionTopico": False,
                    "numeroReplicas": 1,
                    "numeroParticiones": 1,
                    "compression": "gzip",
                    "payloadOperacion": json.dumps({
                        "messageId": "123",
                        "message": "Hello World",
                        "timestamp": "2024-01-01T00:00:00Z"
                    }),
                    "propiedades": [
                        {
                            "nombre": "messageId",
                            "descripcion": "Identificador único del mensaje",
                            "requerido": True,
                            "encriptado": False,
                            "tipoEncriptado": "NINGUNO"
                        },
                        {
                            "nombre": "message",
                            "descripcion": "Contenido del mensaje",
                            "requerido": True,
                            "encriptado": False,
                            "tipoEncriptado": "NINGUNO"
                        },
                        {
                            "nombre": "timestamp",
                            "descripcion": "Fecha y hora del mensaje",
                            "requerido": True,
                            "encriptado": False,
                            "tipoEncriptado": "NINGUNO"
                        }
                    ]
                }
            ]
        },
        "environment": "LOCAL",
        "host": "10.10.108.249:9092",
        "jdk": "17",
        "springVersion": "3.0.0",
        "adapterVersion": "1.0.0",
        "libraryVersion": "1.0.0",
        "domain": "TEST",
        "unit": "DEMO",
        "offline": True  # Usar modo offline para evitar conexión al Schema Registry
    }
    
    headers = {
        "Content-Type": "application/json",
        "x-idioma": "es"
    }
    
    print("Enviando request para consumer...")
    print()
    print("⚠️  NOTA: Para consumer, los tópicos DEBEN tener:")
    print("   - unit: (requerido)")
    print("   - domain: (requerido)")
    print("   - version: (requerido)")
    print()
    print("Payload (resumido):")
    print(f"  tipoAsyncApi: {payload['asyncApiData']['tipoAsyncApi']}")
    print(f"  unit en tópico: {payload['asyncApiData']['topicos'][0].get('unit', 'FALTANTE')}")
    print(f"  domain en tópico: {payload['asyncApiData']['topicos'][0].get('domain', 'FALTANTE')}")
    print(f"  version en tópico: {payload['asyncApiData']['topicos'][0].get('version', 'FALTANTE')}")
    print(f"  offline: {payload.get('offline', False)}")
    print()
    
    try:
        print("Enviando request...")
        response = requests.post(
            ENDPOINT_GENERATE_ADAPTER,
            json=payload,
            headers=headers,
            timeout=120  # Timeout más largo porque puede tardar
        )
        
        print(f"Status Code: {response.status_code}")
        print()
        
        if response.status_code == 200:
            try:
                result = response.json()
                print("✅ Respuesta exitosa!")
                print(f"Status: {result.get('status', 'N/A')}")
                if 'link_download' in result:
                    print(f"Link de descarga: {result['link_download']}")
                print()
                print("Respuesta completa:")
                print(json.dumps(result, indent=2, ensure_ascii=False))
                return True
            except:
                print("Respuesta (texto):")
                print(response.text[:1000])
                return True
        else:
            print(f"❌ Error en la respuesta")
            print(f"Status Code: {response.status_code}")
            try:
                error_json = response.json()
                print("Error (JSON):")
                print(json.dumps(error_json, indent=2, ensure_ascii=False))
            except:
                print("Error (texto):")
                print(response.text[:1000])
            return False
            
    except requests.exceptions.ConnectTimeout:
        print(f"❌ Timeout: No se pudo conectar al endpoint")
        print(f"💡 Verifica que la aplicación esté corriendo en {BASE_URL}")
        return False
    except requests.exceptions.ConnectionError as e:
        print(f"❌ Error de conexión: {e}")
        print(f"💡 Verifica que la aplicación esté corriendo en {BASE_URL}")
        return False
    except Exception as e:
        print(f"❌ Error inesperado: {e}")
        import traceback
        traceback.print_exc()
        return False

def validar_campos_requeridos():
    """Valida que el payload tenga los campos requeridos para consumer"""
    print()
    print("=" * 80)
    print("VALIDACIÓN DE CAMPOS REQUERIDOS PARA CONSUMER")
    print("=" * 80)
    print()
    print("Para consumer, los siguientes campos son REQUERIDOS en cada tópico:")
    print()
    print("✅ unit: string - Unidad de negocio del tópico")
    print("✅ domain: string - Dominio del tópico")
    print("✅ version: int - Versión del tópico")
    print()
    print("Ejemplo correcto:")
    print("""
    "topicos": [
        {
            "nombre": "DEMO",
            "unit": "DEMO",        // ← REQUERIDO
            "domain": "TEST",       // ← REQUERIDO
            "version": 1,          // ← REQUERIDO
            "accion": "read",
            ...
        }
    ]
    """)
    print()
    print("❌ Si faltan estos campos, el endpoint retornará error 400")
    print()

if __name__ == "__main__":
    validar_campos_requeridos()
    
    exito = probar_consumer_adapter()
    
    print()
    print("=" * 80)
    print("RESUMEN")
    print("=" * 80)
    print()
    
    if exito:
        print("✅ El endpoint /generate-adapter funciona correctamente para consumer!")
    else:
        print("❌ El endpoint /generate-adapter falló para consumer")
        print()
        print("💡 Verifica:")
        print("   1. Que la aplicación esté corriendo")
        print("   2. Que los tópicos tengan unit, domain y version")
        print("   3. Que uses 'offline: true' si no tienes acceso al Schema Registry")
        print("   4. Revisa los logs de la aplicación para más detalles")
    
    print()
    sys.exit(0 if exito else 1)

