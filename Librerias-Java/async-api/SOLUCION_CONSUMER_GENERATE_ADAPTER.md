# 🔧 Solución: Endpoint `/generate-adapter` no funciona para Consumer

## 📋 Problema

El endpoint `/generate-adapter` no funciona cuando `tipoAsyncApi: "consumer"`.

---

## ✅ Soluciones Aplicadas

### 1. Validación de Campos Requeridos

**Problema:** Para consumer, los tópicos necesitan los campos `unit`, `domain` y `version`, pero estos son opcionales en el modelo.

**Solución:** Se agregó validación específica en `adapter_controller.py` que verifica que estos campos estén presentes cuando `tipoAsyncApi: "consumer"`.

### 2. Mejor Manejo de Errores

**Problema:** Los errores no se capturaban correctamente y no se mostraban mensajes claros.

**Solución:** 
- ✅ Se agregó manejo de excepciones en cada paso del proceso
- ✅ Mensajes de error más descriptivos
- ✅ Soporte para modo debug (agregar `"debug": true` al request)

### 3. Mejora en Schema Registry Client

**Problema:** Cuando no puede conectarse al Schema Registry, lanza excepción incluso en modo offline.

**Solución:** Se mejoró el manejo para que en modo offline no intente conectarse y solo muestre advertencias.

---

## 📝 Campos Requeridos para Consumer

Cuando `tipoAsyncApi: "consumer"`, **cada tópico DEBE tener**:

```json
{
  "topicos": [
    {
      "nombre": "DEMO",
      "unit": "DEMO",      // ← REQUERIDO para consumer
      "domain": "TEST",     // ← REQUERIDO para consumer
      "version": 1,        // ← REQUERIDO para consumer
      "accion": "read",
      ...
    }
  ]
}
```

**Si faltan estos campos, el endpoint retornará error 400 con un mensaje claro.**

---

## 🚀 Cómo Usar

### Ejemplo de Request Correcto para Consumer

```json
{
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
        "certificatesFormat": null
      }
    ],
    "topicos": [
      {
        "nombre": "DEMO",
        "unit": "DEMO",        // ← IMPORTANTE: Requerido
        "domain": "TEST",      // ← IMPORTANTE: Requerido
        "version": 1,          // ← IMPORTANTE: Requerido
        "accion": "read",
        "particionTopico": False,
        "numeroReplicas": 1,
        "numeroParticiones": 1,
        "compression": "gzip",
        "payloadOperacion": "{\"messageId\":\"123\",\"message\":\"Hello World\",\"timestamp\":\"2024-01-01T00:00:00Z\"}",
        "propiedades": [
          {
            "nombre": "messageId",
            "descripcion": "Identificador único del mensaje",
            "requerido": true,
            "encriptado": false,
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
  "offline": true  // ← Recomendado si no tienes acceso al Schema Registry
}
```

---

## 🔍 Validación

### Script de Validación

Ejecuta el script de validación específico para consumer:

```bash
python3 validar_consumer_adapter.py
```

Este script:
- ✅ Valida los campos requeridos
- ✅ Prueba el endpoint con un request de ejemplo
- ✅ Muestra mensajes de error claros si algo falla

---

## 🔧 Diferencias entre Producer y Consumer

### Producer

```json
{
  "tipoAsyncApi": "producer",
  "topicos": [
    {
      "nombre": "DEMO",
      // unit, domain, version NO son requeridos
      // Se usan unidad y dominio del nivel superior
      "accion": "add",
      ...
    }
  ]
}
```

**Nombre del tópico generado:** `TP-DEMO-TEST-V1-DEMO-ADD`

### Consumer

```json
{
  "tipoAsyncApi": "consumer",
  "topicos": [
    {
      "nombre": "DEMO",
      "unit": "DEMO",      // ← REQUERIDO
      "domain": "TEST",     // ← REQUERIDO
      "version": 1,        // ← REQUERIDO
      "accion": "read",
      ...
    }
  ]
}
```

**Nombre del tópico generado:** `TP-DEMO-TEST-V1-DEMO-READ`

---

## ⚠️ Errores Comunes

### Error 1: Campos faltantes

```
{
  "status": "error",
  "message": "Validation error: campos requeridos faltantes para consumer",
  "details": [
    "topicos[0].unit es requerido para consumer",
    "topicos[0].domain es requerido para consumer"
  ]
}
```

**Solución:** Agrega `unit`, `domain` y `version` a cada tópico.

### Error 2: Error al generar adaptador

```
{
  "status": "error",
  "message": "Error al generar adaptador consumer",
  "details": "..."
}
```

**Solución:** 
- Verifica los logs de la aplicación
- Usa `"debug": true` en el request para ver el stack trace completo
- Asegúrate de que `offline: true` si no tienes acceso al Schema Registry

### Error 3: Error de conexión al Schema Registry

Si no tienes acceso al Schema Registry:
- ✅ Usa `"offline": true` en el request
- ✅ El servicio generará los esquemas desde el `payloadOperacion`

---

## ✅ Verificación Rápida

1. **Verifica que los tópicos tengan los campos requeridos:**
   ```bash
   python3 validar_consumer_adapter.py
   ```

2. **Prueba el endpoint manualmente:**
   ```bash
   curl -X POST http://localhost:9090/ftt/specs-generator/v1/generate-adapter \
     -H "Content-Type: application/json" \
     -H "x-idioma: es" \
     -d @consumer_request.json
   ```

3. **Revisa los logs de la aplicación** si hay errores

---

## 📌 Resumen

✅ **Validación de campos requeridos agregada**
✅ **Mejor manejo de errores con mensajes claros**
✅ **Soporte mejorado para modo offline**
✅ **Script de validación específico para consumer**

**¡Ahora el endpoint `/generate-adapter` debería funcionar correctamente para consumer!** 🚀

---

## 🔗 Ver También

- `SOLUCION_ENDPOINT_ASYNC_APIS.md` - Solución para el endpoint `/async-apis`
- `validar_consumer_adapter.py` - Script de validación para consumer
- `validar_servicios.py` - Script de validación general

