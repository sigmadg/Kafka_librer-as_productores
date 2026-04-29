# ✅ Verificación del Request para `/generate-adapter`

## 📋 Estructura Correcta del Request

El request debe tener esta estructura:

```json
{
  "asyncApiData": {
    "unidad": "DEMO",
    "dominio": "TEST",
    "version": "1",
    "descripcion": "...",
    "tipoAsyncApi": "producer",
    "tipoEsquema": "AVRO",
    "ambientes": [...],
    "topicos": [...]
  },
  "environment": "LOCAL",
  "host": "localhost:9092",
  "jdk": "17",
  "springVersion": "3.0.0",
  "adapterVersion": "1.0.0",
  "libraryVersion": "1.0.0",
  "domain": "TEST",
  "unit": "DEMO",
  "offline": false
}
```

---

## ✅ Campos Requeridos

### Nivel Superior:
- ✅ `asyncApiData` (objeto AsyncApiRequest)
- ✅ `environment` (string) - Debe coincidir con `nombre` de uno de los ambientes
- ✅ `host` (string)
- ✅ `jdk` (string) - `"17"` o `"21"`
- ✅ `springVersion` (string) - `"2.7.0"`, `"3.0.0"`, `"3.1.0"`, etc. (o solo `"2"` o `"3"`)
- ✅ `adapterVersion` (string)
- ✅ `libraryVersion` (string)
- ✅ `domain` (string)
- ✅ `unit` (string)

### Opcionales:
- `offline` (boolean) - Por defecto: `false`
- `suffix` (string) - Sufijo opcional para el nombre de la librería

---

## 🔧 Procesamiento de `springVersion`

El código ahora procesa `springVersion` automáticamente:

- `"3.0.0"` → Se convierte a `3` → `version_key: "17-3"`
- `"2.7.0"` → Se convierte a `2` → `version_key: "17-2"`
- `"3"` → Se convierte a `3` → `version_key: "17-3"`
- `3` → Se mantiene como `3` → `version_key: "17-3"`

**Puedes enviar `springVersion` como:**
- Versión completa: `"3.0.0"`, `"2.7.0"`, `"3.1.0"`, etc.
- Solo número mayor: `"3"`, `"2"`

---

## ✅ Valores Válidos

### `jdk`:
- `"17"` - JDK 17
- `"21"` - JDK 21

### `springVersion`:
- `"2.7.0"`, `"2.8.0"`, `"2"` → Genera `version_key: "{jdk}-2"`
- `"3.0.0"`, `"3.1.0"`, `"3"` → Genera `version_key: "{jdk}-3"`

### `tipoAsyncApi` (dentro de `asyncApiData`):
- `"producer"` - Para generar librería producer
- `"consumer"` - Para generar librería consumer

### `environment`:
- Debe coincidir exactamente con el `nombre` de uno de los ambientes en `asyncApiData.ambientes`
- Ejemplo: Si tienes `{"nombre": "LOCAL", ...}`, entonces `environment: "LOCAL"`

---

## ❌ Errores Comunes

### Error 1: `environment` no coincide
**Síntoma:** El ambiente especificado no se encuentra en `asyncApiData.ambientes`

**Solución:** Verifica que `environment` coincida exactamente con `nombre` de uno de los ambientes.

### Error 2: `KeyError: '17-3.0.0'`
**Síntoma:** El código está generando una clave incorrecta

**Solución:** 
- ✅ Ya está corregido en el código
- **Reinicia el servidor** para que los cambios surtan efecto

### Error 3: Campos faltantes
**Síntoma:** Error de validación de Pydantic

**Solución:** Verifica que todos los campos requeridos estén presentes.

---

## 🧪 Ejemplo Completo de Request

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
  "host": "localhost:9092",
  "jdk": "17",
  "springVersion": "3.0.0",
  "adapterVersion": "1.0.0",
  "libraryVersion": "1.0.0",
  "domain": "TEST",
  "unit": "DEMO",
  "offline": false
}
```

---

## 💡 Tips

1. **`springVersion` puede ser versión completa o solo número mayor:**
   - ✅ `"3.0.0"` - Funciona
   - ✅ `"3"` - También funciona

2. **`environment` debe coincidir exactamente:**
   - Si el ambiente se llama `"LOCAL"`, usa `environment: "LOCAL"`
   - Es case-sensitive

3. **Verifica que todos los campos requeridos estén presentes**

---

**¡Con esta estructura de request debería funcionar correctamente!** 🚀

