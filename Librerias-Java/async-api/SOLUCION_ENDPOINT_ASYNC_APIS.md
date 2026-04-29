# 🔧 Solución: Endpoint `/async-apis` no responde

## 📋 Problema

El endpoint `/async-apis` no está respondiendo y necesitas validar tanto consumidor como productor con los servicios en `https://10.10.108.249`.

---

## ✅ Soluciones Aplicadas

### 1. Script de Validación Completo

Se ha creado el script `validar_servicios.py` que:
- ✅ Verifica la conexión al Schema Registry (HTTP y HTTPS)
- ✅ Prueba el endpoint `/async-apis` con **Producer**
- ✅ Prueba el endpoint `/async-apis` con **Consumer**
- ✅ Muestra un resumen completo de la validación

### 2. Actualización del Schema Registry Client

Se actualizó `SchemaRegistryClient` para:
- ✅ Soportar conexiones HTTPS
- ✅ Manejar certificados SSL sin verificación (para desarrollo)
- ✅ Mejorar el manejo de timeouts

### 3. Script de Verificación del Schema Registry Mejorado

Se actualizó `VERIFICAR_SCHEMA_REGISTRY.py` para:
- ✅ Probar tanto HTTP como HTTPS
- ✅ Mostrar resultados detallados de cada protocolo

---

## 🚀 Cómo Usar

### Paso 1: Verificar Schema Registry

```bash
python3 VERIFICAR_SCHEMA_REGISTRY.py
```

Este script probará:
- `http://10.10.108.249:8081`
- `https://10.10.108.249:8081`

### Paso 2: Validar Todo el Sistema

```bash
python3 validar_servicios.py
```

Este script:
1. Verifica la conexión al Schema Registry
2. Prueba el endpoint `/async-apis` con Producer
3. Prueba el endpoint `/async-apis` con Consumer

---

## 📝 Configuración del Schema Registry

### Configuración Actual

En `src/resources/config.yml`:

```yaml
registry:
  implementation: schema-registry
  url: http://10.10.108.249:8081
  basicAuth: V0FMNDNNVVZNM0VPM01NUTpPOURSWjQzeVdYSkp4dFJURlZVa21yUE5ERUc5Z0hNMXdVK25RK1kycUI3cE1VUmc2WVRBdEdZaHRTZFJlaWly
```

### Si Necesitas Usar HTTPS

Si el Schema Registry está disponible solo en HTTPS, actualiza la configuración:

```yaml
registry:
  implementation: schema-registry
  url: https://10.10.108.249:8081  # Cambiar a HTTPS
  basicAuth: V0FMNDNNVVZNM0VPM01NUTpPOURSWjQzeVdYSkp4dFJURlZVa21yUE5ERUc5Z0hNMXdVK25RK1kycUI3cE1VUmc2WVRBdEdZaHRTZFJlaWly
```

**Nota:** El cliente ahora soporta HTTPS automáticamente y deshabilitará la verificación de certificados para desarrollo.

---

## 🔍 Verificar el Endpoint `/async-apis`

### URL Completa del Endpoint

```
POST http://localhost:9090/ftt/specs-generator/v1/async-apis
```

**Importante:** El endpoint requiere el basepath `/ftt/specs-generator/v1`

### Ejemplo de Request - Producer

```json
{
  "unidad": "DEMO",
  "dominio": "TEST",
  "version": "1",
  "descripcion": "Ejemplo de contrato AsyncAPI para producer",
  "numeroParticiones": 1,
  "numeroReplicas": 1,
  "idCliente": "DEMO-CLIENT-001",
  "tipoAsyncApi": "producer",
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
      "unit": "DEMO",
      "domain": "TEST",
      "version": 1,
      "accion": "add",
      "particionTopico": false,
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
        },
        {
          "nombre": "message",
          "descripcion": "Contenido del mensaje",
          "requerido": true,
          "encriptado": false,
          "tipoEncriptado": "NINGUNO"
        },
        {
          "nombre": "timestamp",
          "descripcion": "Fecha y hora del mensaje",
          "requerido": true,
          "encriptado": false,
          "tipoEncriptado": "NINGUNO"
        }
      ]
    }
  ]
}
```

### Ejemplo de Request - Consumer

```json
{
  "unidad": "DEMO",
  "dominio": "TEST",
  "version": "1",
  "descripcion": "Ejemplo de contrato AsyncAPI para consumer",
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
      "unit": "DEMO",
      "domain": "TEST",
      "version": 1,
      "accion": "read",
      "particionTopico": false,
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
        },
        {
          "nombre": "message",
          "descripcion": "Contenido del mensaje",
          "requerido": true,
          "encriptado": false,
          "tipoEncriptado": "NINGUNO"
        },
        {
          "nombre": "timestamp",
          "descripcion": "Fecha y hora del mensaje",
          "requerido": true,
          "encriptado": false,
          "tipoEncriptado": "NINGUNO"
        }
      ]
    }
  ]
}
```

---

## 🔧 Solución de Problemas

### Problema 1: El endpoint no responde

**Verifica:**
1. ✅ La aplicación está corriendo: `python3 app.py`
2. ✅ El puerto es correcto: `http://localhost:9090`
3. ✅ El basepath es correcto: `/ftt/specs-generator/v1`
4. ✅ La URL completa: `http://localhost:9090/ftt/specs-generator/v1/async-apis`

### Problema 2: Error de conexión al Schema Registry

**Opciones:**
1. **Usar modo offline** (recomendado si no tienes acceso):
   - El endpoint `/async-apis` NO requiere Schema Registry
   - Solo genera el contrato AsyncAPI YAML
   - No necesita conexión a servicios externos

2. **Actualizar la configuración**:
   - Verifica que la IP `10.10.108.249` sea accesible
   - Prueba con `python3 VERIFICAR_SCHEMA_REGISTRY.py`
   - Si solo funciona HTTPS, actualiza `config.yml` a `https://10.10.108.249:8081`

### Problema 3: Timeout en conexiones

**Solución:**
- El cliente ahora tiene timeout de 10 segundos
- Si el Schema Registry no está disponible, el endpoint `/async-apis` seguirá funcionando
- El endpoint NO requiere Schema Registry para funcionar

---

## ✅ Verificación Rápida

Ejecuta estos comandos para verificar todo:

```bash
# 1. Verificar Schema Registry
python3 VERIFICAR_SCHEMA_REGISTRY.py

# 2. Validar todo el sistema
python3 validar_servicios.py

# 3. Probar endpoint manualmente con curl
curl -X POST http://localhost:9090/ftt/specs-generator/v1/async-apis \
  -H "Content-Type: application/json" \
  -H "x-idioma: es" \
  -d @ejemplo_producer.json
```

---

## 📌 Notas Importantes

1. **El endpoint `/async-apis` NO requiere Kafka ni Schema Registry** - Solo genera el contrato YAML
2. **El endpoint `/generate-adapter` SÍ puede requerir Schema Registry** - Pero puedes usar `offline: true`
3. **HTTPS está soportado** - El cliente maneja automáticamente conexiones HTTPS
4. **La validación de certificados SSL está deshabilitada** - Para desarrollo (puedes habilitarla si es necesario)

---

## 🎯 Resumen

✅ Scripts de validación creados
✅ Soporte HTTPS agregado al Schema Registry Client
✅ Documentación completa de uso
✅ Ejemplos de requests para Producer y Consumer

**¡Ahora puedes validar tanto consumidor como productor con los servicios en `10.10.108.249`!** 🚀

