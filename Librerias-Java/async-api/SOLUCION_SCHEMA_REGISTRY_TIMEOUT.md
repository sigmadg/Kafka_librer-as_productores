# 🔧 Solución: ConnectTimeout al Schema Registry

## 🔍 Problema

El error es:
```
requests.exceptions.ConnectTimeout: HTTPConnectionPool(host='10.10.174.104', port=8081): 
Max retries exceeded with url: /subjects/TP-DEMO-TEST-V1-DEMO-ADD-value/versions
```

**Causa:** El servicio está intentando conectarse al **Schema Registry** en `10.10.174.104:8081` para descargar los esquemas Avro, pero no puede conectarse (timeout).

---

## ✅ Solución: Usar Modo Offline

Agrega `"offline": true` en tu request para evitar la conexión al Schema Registry.

### Request Corregido:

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
  "offline": true
}
```

**Nota importante:** Agrega `"offline": true` al nivel superior del JSON.

---

## 🔄 ¿Qué Hace `offline: true`?

Cuando `offline: true`:
- ✅ **NO intenta conectarse** al Schema Registry
- ✅ **NO descarga esquemas** desde el Schema Registry
- ✅ **Genera los esquemas** directamente desde el `payloadOperacion` del request
- ✅ **Funciona sin conexión** a servicios externos

Cuando `offline: false` (o no se especifica):
- ❌ **Intenta conectarse** al Schema Registry configurado
- ❌ **Descarga esquemas** desde el Schema Registry
- ❌ **Requiere conexión** al Schema Registry (`10.10.174.104:8081`)

---

## 📝 Estructura Correcta del Request

```json
{
  "asyncApiData": {
    "unidad": "DEMO",
    "dominio": "TEST",
    "version": "1",
    "descripcion": "Ejemplo",
    "numeroParticiones": 1,
    "numeroReplicas": 1,
    "idCliente": "DEMO-CLIENT-001",
    "tipoAsyncApi": "producer",
    "tipoEsquema": "AVRO",
    "ambientes": [
      {
        "nombre": "LOCAL",
        "nombreCorto": "LOCAL",
        "descripcion": "Local",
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
        "payloadOperacion": "{\"messageId\":\"123\",\"message\":\"Hello\"}",
        "propiedades": [...]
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

---

## 🔧 Configuración del Schema Registry

El Schema Registry está configurado en `config.yml`:

```yaml
registry:
  url: http://10.10.174.104:8081
```

**Si necesitas usar el Schema Registry:**
1. Asegúrate de que el servidor `10.10.174.104:8081` esté accesible
2. Verifica conectividad de red
3. Usa `"offline": false` o simplemente omite el campo

**Si NO tienes acceso al Schema Registry:**
- Usa `"offline": true` en el request
- El servicio generará los esquemas desde el `payloadOperacion`

---

## ✅ Resumen

**El body del request está bien formado.** El problema es la conexión al Schema Registry.

**Solución rápida:** Agrega `"offline": true` al request.

**Ejemplo en Postman:**
```json
{
  "asyncApiData": {...},
  "offline": true,
  ...
}
```

---

**¡Con `offline: true` debería funcionar sin problemas!** 🚀

