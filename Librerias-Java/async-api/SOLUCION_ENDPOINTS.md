# 🔧 Solución: Endpoints `/async-apis` y `/generate-adapter`

## ✅ Problemas Solucionados

1. **Clase duplicada eliminada**: Se eliminó la definición duplicada de `AsyncApiRequest` en `src/dto/async_api.py`
2. **Manejo de errores mejorado**: Ahora los errores de validación se muestran en formato JSON en lugar de HTML del debugger
3. **Validación de request body**: Se agregó validación para requests vacíos

## 📍 URLs Correctas de los Endpoints

**IMPORTANTE**: Los endpoints requieren el **basepath** configurado en la aplicación.

### Basepath Configurado
Según `src/resources/config.yml`, el basepath es: `/ftt/specs-generator/v1`

### URLs Completas:

1. **Generar AsyncAPI**:
   ```
   POST http://localhost:9090/ftt/specs-generator/v1/async-apis
   ```

2. **Generar Adaptador**:
   ```
   POST http://localhost:9090/ftt/specs-generator/v1/generate-adapter
   ```

3. **Health Check**:
   ```
   GET http://localhost:9090/ftt/specs-generator/v1/actuator/health
   GET http://localhost:9090/ftt/specs-generator/v1/status
   ```

## 📝 Ejemplo de Request para `/async-apis`

```json
{
  "unidad": "DEMO",
  "dominio": "TEST",
  "version": "1",
  "descripcion": "Ejemplo de contrato AsyncAPI",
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
      "host": "localhost:9092",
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
        }
      ]
    }
  ]
}
```

## 📝 Ejemplo de Request para `/generate-adapter`

```json
{
  "asyncApiData": {
    "unidad": "DEMO",
    "dominio": "TEST",
    "version": "1",
    "descripcion": "Ejemplo de adaptador producer",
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
        "host": "localhost:9092",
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
        "payloadOperacion": "{\"messageId\":\"123\",\"message\":\"Hello World\"}",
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
  "host": "localhost:9092",
  "jdk": "17",
  "springVersion": "3.0.0",
  "adapterVersion": "1.0.0",
  "libraryVersion": "1.0.0",
  "domain": "TEST",
  "unit": "DEMO",
  "offline": true
}
```

## 🔍 Campos Requeridos

### Para `/async-apis`:
- ✅ `unidad` (string)
- ✅ `dominio` (string)
- ✅ `version` (string)
- ✅ `descripcion` (string)
- ✅ `numeroParticiones` (int)
- ✅ `numeroReplicas` (int)
- ✅ `idCliente` (string)
- ✅ `tipoAsyncApi` ("producer" | "consumer")
- ✅ `tipoEsquema` ("AVRO" | "JSON")
- ✅ `ambientes` (array)
- ✅ `topicos` (array)

### Para `/generate-adapter`:
Todos los campos anteriores dentro de `asyncApiData`, más:
- ✅ `environment` (string)
- ✅ `host` (string)
- ✅ `jdk` (string) - "17" o "21"
- ✅ `springVersion` (string) - "2.7.0", "3.0.0", etc.
- ✅ `adapterVersion` (string)
- ✅ `libraryVersion` (string)
- ✅ `domain` (string)
- ✅ `unit` (string)

## 🚨 Errores Comunes y Soluciones

### Error: "Base Path no encontrado"
**Causa**: No estás usando el basepath correcto en la URL.

**Solución**: Usa la URL completa con el basepath:
```
❌ http://localhost:9090/async-apis
✅ http://localhost:9090/ftt/specs-generator/v1/async-apis
```

### Error: "Validation error"
**Causa**: Faltan campos requeridos en el request.

**Solución**: Asegúrate de incluir todos los campos requeridos. El error ahora mostrará exactamente qué campos faltan en formato JSON.

### Error: "Request body is required"
**Causa**: El request body está vacío o no se envió.

**Solución**: Asegúrate de enviar un JSON válido en el body del request.

## 🧪 Probar los Endpoints

### Con curl:

```bash
# Health Check
curl -X GET http://localhost:9090/ftt/specs-generator/v1/actuator/health

# Generar AsyncAPI
curl -X POST http://localhost:9090/ftt/specs-generator/v1/async-apis \
  -H "Content-Type: application/json" \
  -d @request_async_api.json

# Generar Adaptador
curl -X POST http://localhost:9090/ftt/specs-generator/v1/generate-adapter \
  -H "Content-Type: application/json" \
  -H "x-idioma: es" \
  -d @request_adapter.json
```

### Con Postman:

1. Configura la variable `base_url` como: `http://localhost:9090/ftt/specs-generator/v1`
2. Usa los endpoints: `{{base_url}}/async-apis` y `{{base_url}}/generate-adapter`

## 📋 Cambios Realizados en el Código

1. **`src/dto/async_api.py`**: Eliminada clase `AsyncApiRequest` duplicada
2. **`src/controllers/async_api_controller.py`**: 
   - Agregado manejo de errores de validación
   - Agregada validación de request body vacío
3. **`src/controllers/adapter_controller.py`**:
   - Agregado manejo de errores de validación
   - Agregada validación de `asyncApiData` requerido
   - Mejorados mensajes de error

## ✅ Verificación

Después de estos cambios, los endpoints deberían:
1. ✅ Responder correctamente cuando se usa el basepath
2. ✅ Mostrar errores de validación en formato JSON (no HTML)
3. ✅ Indicar claramente qué campos faltan o son inválidos

