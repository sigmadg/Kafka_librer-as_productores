#!/usr/bin/env python3
"""
Script para analizar el request y detectar problemas comunes
"""

import json
import sys

# Request del usuario
request_json = '''{
    "environment":"ENTORNO DE DESARROLLO",
    "host":"localhost:9092",
    "domain":"BALANCES-GLOBALES",
    "unit":"CREDITO",
    "asyncApiData":{
        "unidad":"CREDITO",
        "dominio":"BALANCES-GLOBALES",
        "version":"1.0.0",
        "descripcion":"Descripción",
        "numeroParticiones":1,
        "numeroReplicas":1,
        "idCliente":"ID-CLIENTE",
        "ambientes":[{
            "nombre":"ENTORNO DE DESARROLLO",
            "nombreCorto":"DEV",
            "descripcion":"ENTORNO DE DESARROLLO",
            "host":"localhost:9092",
            "particiones":1,
            "replicas":1,
            "numeroBrokers":1,
            "esquemaSeguridad":"plaintext",
            "certificatesFormat":null
        }],
        "topicos":[{
            "nombre":"FUNCIONALIDAD-DEL-TOPICO",
            "unit":"CREDITO-BALANCES",
            "domain":"GLOBALES",
            "version":1,
            "accion":"add",
            "propiedades":[],
            "particionTopico":false,
            "numeroReplicas":1,
            "numeroParticiones":1,
            "compression":"none",
            "payloadOperacion":"{}"
        }],
        "tipoAsyncApi":"producer",
        "tipoEsquema":"AVRO"
    },
    "jdk":"21",
    "springVersion":"3",
    "libraryVersion":"1.0.1",
    "adapterVersion":"0.0.1"
}'''

def analizar_request():
    print("=" * 80)
    print("ANÁLISIS DEL REQUEST")
    print("=" * 80)
    print()
    
    try:
        payload = json.loads(request_json)
    except Exception as e:
        print(f"❌ Error al parsear JSON: {e}")
        return
    
    async_api_data = payload.get("asyncApiData", {})
    tipo_async_api = async_api_data.get("tipoAsyncApi", "")
    
    print(f"Tipo AsyncAPI: {tipo_async_api}")
    print()
    
    # Verificar campos requeridos
    print("1. VERIFICACIÓN DE CAMPOS REQUERIDOS")
    print("-" * 80)
    
    campos_requeridos = {
        "asyncApiData": payload.get("asyncApiData") is not None,
        "environment": payload.get("environment") is not None,
        "host": payload.get("host") is not None,
        "domain": payload.get("domain") is not None,
        "unit": payload.get("unit") is not None,
        "jdk": payload.get("jdk") is not None,
        "springVersion": payload.get("springVersion") is not None,
        "adapterVersion": payload.get("adapterVersion") is not None,
        "libraryVersion": payload.get("libraryVersion") is not None,
    }
    
    for campo, presente in campos_requeridos.items():
        status = "✅" if presente else "❌"
        print(f"  {status} {campo}: {'Presente' if presente else 'FALTANTE'}")
    
    print()
    
    # Verificar asyncApiData
    print("2. VERIFICACIÓN DE asyncApiData")
    print("-" * 80)
    
    async_campos_requeridos = {
        "unidad": async_api_data.get("unidad"),
        "dominio": async_api_data.get("dominio"),
        "version": async_api_data.get("version"),
        "descripcion": async_api_data.get("descripcion"),
        "tipoAsyncApi": async_api_data.get("tipoAsyncApi"),
        "tipoEsquema": async_api_data.get("tipoEsquema"),
        "ambientes": async_api_data.get("ambientes"),
        "topicos": async_api_data.get("topicos"),
    }
    
    for campo, valor in async_campos_requeridos.items():
        status = "✅" if valor is not None and valor != [] else "❌"
        print(f"  {status} {campo}: {valor if valor is not None else 'FALTANTE'}")
    
    print()
    
    # Verificar tópicos
    print("3. VERIFICACIÓN DE TÓPICOS")
    print("-" * 80)
    
    topicos = async_api_data.get("topicos", [])
    if not topicos:
        print("  ❌ No hay tópicos definidos")
    else:
        for idx, topico in enumerate(topicos):
            print(f"  Tópico {idx}:")
            print(f"    nombre: {topico.get('nombre', 'FALTANTE')}")
            print(f"    accion: {topico.get('accion', 'FALTANTE')}")
            
            if tipo_async_api == "consumer":
                print(f"    ⚠️  Para CONSUMER, estos campos son REQUERIDOS:")
                print(f"      unit: {topico.get('unit', 'FALTANTE')}")
                print(f"      domain: {topico.get('domain', 'FALTANTE')}")
                print(f"      version: {topico.get('version', 'FALTANTE')}")
            else:
                print(f"    ℹ️  Para PRODUCER, unit/domain/version en tópico son OPCIONALES")
                print(f"      unit: {topico.get('unit', 'No requerido')}")
                print(f"      domain: {topico.get('domain', 'No requerido')}")
                print(f"      version: {topico.get('version', 'No requerido')}")
                print(f"    ℹ️  Se usan unidad/dominio del nivel superior: {async_api_data.get('unidad')}/{async_api_data.get('dominio')}")
    
    print()
    
    # Verificar ambiente
    print("4. VERIFICACIÓN DE AMBIENTE")
    print("-" * 80)
    
    environment = payload.get("environment")
    ambientes = async_api_data.get("ambientes", [])
    
    if not ambientes:
        print("  ❌ No hay ambientes definidos")
    else:
        ambiente_encontrado = None
        for amb in ambientes:
            if amb.get("nombre") == environment:
                ambiente_encontrado = amb
                break
        
        if ambiente_encontrado:
            print(f"  ✅ Ambiente '{environment}' encontrado")
            print(f"    host: {ambiente_encontrado.get('host')}")
        else:
            print(f"  ❌ Ambiente '{environment}' NO encontrado en la lista")
            print(f"  Ambientes disponibles: {[a.get('nombre') for a in ambientes]}")
    
    print()
    
    # Verificar construcción del nombre del tópico
    print("5. CONSTRUCCIÓN DEL NOMBRE DEL TÓPICO")
    print("-" * 80)
    
    if topicos:
        topico = topicos[0]
        if tipo_async_api == "producer":
            # Para producer: TP-{unidad}-{dominio}-V{version}-{nombre}-{accion}
            unidad = async_api_data.get("unidad", "").upper()
            dominio = async_api_data.get("dominio", "").upper()
            version = topico.get("version", async_api_data.get("version", "1"))
            nombre = topico.get("nombre", "").upper()
            accion = topico.get("accion", "").upper()
            
            topic_name = f"TP-{unidad}-{dominio}-V{version}-{nombre}-{accion}".replace(" ", "-")
            print(f"  Para PRODUCER:")
            print(f"    Nombre generado: {topic_name}")
            print(f"    Usa: unidad={unidad}, dominio={dominio} (del nivel superior)")
        else:
            # Para consumer: TP-{unit}-{domain}-V{version}-{nombre}-{accion}
            unit = topico.get("unit", "").upper()
            domain = topico.get("domain", "").upper()
            version = topico.get("version", 1)
            nombre = topico.get("nombre", "").upper()
            accion = topico.get("accion", "").upper()
            
            if not unit or not domain or version is None:
                print(f"  ❌ Para CONSUMER faltan campos requeridos:")
                if not unit:
                    print(f"      unit: FALTANTE")
                if not domain:
                    print(f"      domain: FALTANTE")
                if version is None:
                    print(f"      version: FALTANTE")
            else:
                topic_name = f"TP-{unit}-{domain}-V{version}-{nombre}-{accion}".replace(" ", "-")
                print(f"  Para CONSUMER:")
                print(f"    Nombre generado: {topic_name}")
                print(f"    Usa: unit={unit}, domain={domain} (del tópico)")
    
    print()
    
    # Problemas detectados
    print("6. PROBLEMAS DETECTADOS")
    print("-" * 80)
    
    problemas = []
    
    if not payload.get("offline", False):
        problemas.append("⚠️  No se especificó 'offline: true' - Puede intentar conectar al Schema Registry")
    
    if tipo_async_api == "producer" and topicos:
        topico = topicos[0]
        if topico.get("unit") or topico.get("domain"):
            problemas.append("ℹ️  Para PRODUCER, los campos unit/domain en tópico son ignorados (se usan unidad/dominio del nivel superior)")
    
    if tipo_async_api == "consumer" and topicos:
        topico = topicos[0]
        if not topico.get("unit") or not topico.get("domain") or topico.get("version") is None:
            problemas.append("❌ Para CONSUMER, faltan campos requeridos en el tópico: unit, domain, version")
    
    if not problemas:
        print("  ✅ No se detectaron problemas obvios")
    else:
        for problema in problemas:
            print(f"  {problema}")
    
    print()
    print("=" * 80)

if __name__ == "__main__":
    analizar_request()

