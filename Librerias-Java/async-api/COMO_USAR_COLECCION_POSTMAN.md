# 📬 Cómo Usar la Colección de Postman

## 🚀 Importar la Colección

1. Abre **Postman**
2. Haz clic en **"Import"** (botón en la esquina superior izquierda)
3. Selecciona el archivo: **`POSTMAN_COLLECTION_COMPLETA.json`**
4. La colección se importará con todas las requests organizadas

---

## 📁 Estructura de la Colección

La colección está organizada en 4 carpetas:

### **1. Health Check**
- `Health Check - Actuator` - GET `/actuator/health`
- `Health Check - Status` - GET `/status`

### **2. Generar AsyncAPI**
- `Generar AsyncAPI - Producer` - POST `/async-apis` (tipo: producer)
- `Generar AsyncAPI - Consumer` - POST `/async-apis` (tipo: consumer)

### **3. Generar Adaptadores**
- `Generar Adaptador - Producer` - POST `/generate-adapter` (producer)
- `Generar Adaptador - Consumer` - POST `/generate-adapter` (consumer)

### **4. Testing**
- `Send Mock Message` - POST `/send-mock` (enviar mensaje de prueba)

---

## ⚙️ Configurar Variables

La colección usa una variable `base_url` que puedes modificar:

1. Haz clic en la colección **"Async-API Specs Generator - Flujo Completo"**
2. Ve a la pestaña **"Variables"**
3. Modifica `base_url` si es necesario:
   - **Valor por defecto:** `http://localhost:9090/ftt/specs-generator/v1`
   - **Producción:** Cambia a la URL de producción

---

## 🎯 Flujo de Uso Recomendado

### **Paso 1: Verificar que el Servicio Esté Corriendo**
1. Ejecuta: **"Health Check - Actuator"** o **"Health Check - Status"**
2. Deberías recibir un `200 OK` con un JSON de respuesta

### **Paso 2: Generar el Contrato AsyncAPI**
1. Ejecuta: **"Generar AsyncAPI - Producer"** o **"Generar AsyncAPI - Consumer"**
2. Modifica el JSON del body según tus necesidades
3. Deberías recibir un `200 OK` con un `link_download` del YAML

### **Paso 3: Generar los Adaptadores (Opcional)**
1. Ejecuta: **"Generar Adaptador - Producer"** o **"Generar Adaptador - Consumer"**
2. Modifica los parámetros según tus necesidades:
   - `jdk`: "17" o "21"
   - `springVersion`: "2.7.0", "3.0.0", etc.
   - `adapterVersion`: Versión del adaptador
   - `environment`: Debe coincidir con uno de los ambientes en `asyncApiData.ambientes`
3. Deberías recibir un `200 OK` con un `link_download` del instalador ZIP

### **Paso 4: Probar el Envío de Mensajes (Opcional)**
1. Ejecuta: **"Send Mock Message"**
2. Modifica el JSON según el tópico que quieras probar
3. Requiere que Kafka esté corriendo

---

## 📝 Personalizar las Requests

### Modificar el Body

Cada request tiene un ejemplo de JSON en el body. Puedes:

1. **Editar directamente** el JSON en Postman
2. **Usar variables** de Postman para valores dinámicos
3. **Guardar como ejemplo** para diferentes casos de uso

### Agregar Headers Adicionales

Puedes agregar headers adicionales en la pestaña **"Headers"** de cada request.

---

## 🔧 Parámetros Importantes

### Para `/async-apis`:
- `tipoAsyncApi`: `"producer"` o `"consumer"`
- `tipoEsquema`: `"AVRO"` o `"JSON"`
- `accion`: `"add"`, `"update"`, `"remove"`, `"read"`
- `compression`: `"none"`, `"snappy"`, `"gzip"`, `"lz4"`
- `esquemaSeguridad`: `"plaintext"` o `"ssl"`

### Para `/generate-adapter`:
- `jdk`: `"17"` o `"21"`
- `springVersion`: `"2.7.0"`, `"3.0.0"`, etc.
- `environment`: Debe coincidir con `nombre` de uno de los ambientes
- `offline`: `true` o `false` (si es `true`, no requiere Schema Registry)

---

## 💡 Tips

1. **Usa las variables de colección** para cambiar fácilmente la URL base
2. **Guarda diferentes ejemplos** como requests separadas para diferentes casos
3. **Revisa la respuesta** para obtener los links de descarga
4. **Valida el JSON** antes de enviar usando el script `VALIDAR_JSON.py`

---

## 🐛 Troubleshooting

### Error 400: "Failed to decode JSON object"
- Verifica que el header `Content-Type: application/json` esté presente y habilitado
- Verifica que el body sea un JSON válido
- Usa el script `VALIDAR_JSON.py` para validar antes de enviar

### Error 404: "Base Path no encontrado"
- Verifica que el servidor esté corriendo
- Verifica que la variable `base_url` sea correcta
- Ejecuta el health check primero

### Error 500: Error interno del servidor
- Revisa los logs del servidor
- Verifica que todos los servicios requeridos estén corriendo (Kafka, S3, etc.)

---

**¡Con esta colección puedes probar todo el flujo completo de async-api!** 🚀

