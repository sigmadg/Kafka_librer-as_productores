#!/usr/bin/env python3
"""
Script para validar la conexión a los servicios y probar el endpoint /async-apis
con consumidor y productor
"""

import requests
import sys
import json
from urllib.parse import urlparse

# Configuración
SERVICIO_IP = "10.10.108.249"
SCHEMA_REGISTRY_PORTS = [8081, 443, 8443]  # Puertos comunes para Schema Registry
BASE_URL = "http://localhost:9090"  # URL base de la aplicación
ENDPOINT_ASYNC_APIS = f"{BASE_URL}/ftt/specs-generator/v1/async-apis"

def verificar_conexion_http_https(url, timeout=5):
    """Verifica conexión con HTTP y HTTPS"""
    resultados = {}
    
    # Probar HTTP
    try:
        response = requests.get(url, timeout=timeout, verify=False)
        resultados['http'] = {
            'exito': True,
            'status_code': response.status_code,
            'mensaje': f'HTTP OK - Status {response.status_code}'
        }
    except requests.exceptions.SSLError:
        # Si hay error SSL, probar sin verificar certificado
        try:
            response = requests.get(url, timeout=timeout, verify=False)
            resultados['http'] = {
                'exito': True,
                'status_code': response.status_code,
                'mensaje': f'HTTP OK (sin verificar SSL) - Status {response.status_code}'
            }
        except Exception as e:
            resultados['http'] = {
                'exito': False,
                'mensaje': f'HTTP Error: {str(e)}'
            }
    except requests.exceptions.ConnectTimeout:
        resultados['http'] = {
            'exito': False,
            'mensaje': f'HTTP Timeout después de {timeout} segundos'
        }
    except requests.exceptions.ConnectionError as e:
        resultados['http'] = {
            'exito': False,
            'mensaje': f'HTTP Connection Error: {str(e)}'
        }
    except Exception as e:
        resultados['http'] = {
            'exito': False,
            'mensaje': f'HTTP Error inesperado: {str(e)}'
        }
    
    # Probar HTTPS
    https_url = url.replace('http://', 'https://')
    try:
        response = requests.get(https_url, timeout=timeout, verify=False)
        resultados['https'] = {
            'exito': True,
            'status_code': response.status_code,
            'mensaje': f'HTTPS OK - Status {response.status_code}'
        }
    except requests.exceptions.SSLError:
        try:
            response = requests.get(https_url, timeout=timeout, verify=False)
            resultados['https'] = {
                'exito': True,
                'status_code': response.status_code,
                'mensaje': f'HTTPS OK (sin verificar SSL) - Status {response.status_code}'
            }
        except Exception as e:
            resultados['https'] = {
                'exito': False,
                'mensaje': f'HTTPS Error: {str(e)}'
            }
    except requests.exceptions.ConnectTimeout:
        resultados['https'] = {
            'exito': False,
            'mensaje': f'HTTPS Timeout después de {timeout} segundos'
        }
    except requests.exceptions.ConnectionError as e:
        resultados['https'] = {
            'exito': False,
            'mensaje': f'HTTPS Connection Error: {str(e)}'
        }
    except Exception as e:
        resultados['https'] = {
            'exito': False,
            'mensaje': f'HTTPS Error inesperado: {str(e)}'
        }
    
    return resultados

def verificar_schema_registry():
    """Verifica la conexión al Schema Registry"""
    print("=" * 80)
    print("VERIFICANDO SCHEMA REGISTRY")
    print("=" * 80)
    print()
    
    url_base = f"http://{SERVICIO_IP}:8081"
    print(f"Probando URL base: {url_base}")
    print()
    
    # Probar endpoint /subjects
    url_subjects = f"{url_base}/subjects"
    print(f"1. Verificando endpoint: {url_subjects}")
    
    try:
        response = requests.get(url_subjects, timeout=5, verify=False)
        print(f"   ✅ Conexión exitosa!")
        print(f"   Status Code: {response.status_code}")
        
        if response.status_code == 200:
            try:
                subjects = response.json()
                print(f"   📋 Subjects encontrados: {len(subjects)}")
                if subjects:
                    print(f"   Primeros 5 subjects: {subjects[:5]}")
            except:
                print(f"   Respuesta: {response.text[:200]}")
            return True
        else:
            print(f"   ⚠️  Status code: {response.status_code}")
            print(f"   Respuesta: {response.text[:200]}")
            return False
    except requests.exceptions.ConnectTimeout:
        print(f"   ❌ Timeout: No se pudo conectar")
        return False
    except requests.exceptions.ConnectionError as e:
        print(f"   ❌ Error de conexión: {e}")
        return False
    except Exception as e:
        print(f"   ❌ Error inesperado: {e}")
        return False

def probar_endpoint_async_apis(tipo_async_api="producer"):
    """Prueba el endpoint /async-apis con un request de ejemplo"""
    print()
    print("=" * 80)
    print(f"PROBANDO ENDPOINT /async-apis - TIPO: {tipo_async_api.upper()}")
    print("=" * 80)
    print()
    print(f"URL: {ENDPOINT_ASYNC_APIS}")
    print()
    
    # Payload de ejemplo
    payload = {
        "unidad": "DEMO",
        "dominio": "TEST",
        "version": "1",
        "descripcion": f"Ejemplo de contrato AsyncAPI para {tipo_async_api}",
        "numeroParticiones": 1,
        "numeroReplicas": 1,
        "idCliente": "DEMO-CLIENT-001",
        "tipoAsyncApi": tipo_async_api,
        "tipoEsquema": "AVRO",
        "ambientes": [
            {
                "nombre": "LOCAL",
                "nombreCorto": "LOCAL",
                "descripcion": "Entorno local de desarrollo",
                "host": f"{SERVICIO_IP}:9092",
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
                "unit": "DEMO",
                "domain": "TEST",
                "version": 1,
                "accion": "add" if tipo_async_api == "producer" else "read",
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
    }
    
    headers = {
        "Content-Type": "application/json",
        "x-idioma": "es"
    }
    
    print("Enviando request...")
    print(f"Payload: {json.dumps(payload, indent=2, ensure_ascii=False)[:500]}...")
    print()
    
    try:
        response = requests.post(
            ENDPOINT_ASYNC_APIS,
            json=payload,
            headers=headers,
            timeout=30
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
                print(response.text[:500])
                return True
        else:
            print(f"❌ Error en la respuesta")
            print(f"Status Code: {response.status_code}")
            print(f"Respuesta: {response.text[:500]}")
            return False
            
    except requests.exceptions.ConnectTimeout:
        print(f"❌ Timeout: No se pudo conectar al endpoint")
        return False
    except requests.exceptions.ConnectionError as e:
        print(f"❌ Error de conexión: {e}")
        print(f"💡 Verifica que la aplicación esté corriendo en {BASE_URL}")
        return False
    except Exception as e:
        print(f"❌ Error inesperado: {e}")
        return False

def main():
    print("=" * 80)
    print("VALIDACIÓN DE SERVICIOS Y ENDPOINT /async-apis")
    print("=" * 80)
    print()
    print(f"Servicio IP: {SERVICIO_IP}")
    print(f"Endpoint: {ENDPOINT_ASYNC_APIS}")
    print()
    
    resultados = {
        'schema_registry': False,
        'producer': False,
        'consumer': False
    }
    
    # 1. Verificar Schema Registry
    resultados['schema_registry'] = verificar_schema_registry()
    
    # 2. Probar endpoint con Producer
    resultados['producer'] = probar_endpoint_async_apis("producer")
    
    # 3. Probar endpoint con Consumer
    resultados['consumer'] = probar_endpoint_async_apis("consumer")
    
    # Resumen
    print()
    print("=" * 80)
    print("RESUMEN DE VALIDACIÓN")
    print("=" * 80)
    print()
    print(f"Schema Registry: {'✅ OK' if resultados['schema_registry'] else '❌ FALLO'}")
    print(f"Endpoint /async-apis (Producer): {'✅ OK' if resultados['producer'] else '❌ FALLO'}")
    print(f"Endpoint /async-apis (Consumer): {'✅ OK' if resultados['consumer'] else '❌ FALLO'}")
    print()
    
    if all(resultados.values()):
        print("✅ Todos los servicios están funcionando correctamente!")
        return 0
    else:
        print("⚠️  Algunos servicios tienen problemas. Revisa los detalles arriba.")
        return 1

if __name__ == "__main__":
    # Deshabilitar warnings de SSL
    import urllib3
    urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)
    
    sys.exit(main())

