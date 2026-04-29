# 🔄 Flujo Completo del Proyecto Async-API

## 📋 Resumen

El proyecto `async-api` es un servicio que genera **contratos AsyncAPI** y luego puede generar **librerías Java/Spring Boot** (adaptadores) para trabajar con Kafka.

---

## 🎯 Flujo Principal

### **Paso 1: Generar el Contrato AsyncAPI** ✅ (Ya funciona)

**Endpoint:** `POST /async-apis`

**Qué hace:**
1. Recibe un JSON con la especificación del contrato
2. Genera un archivo **AsyncAPI YAML** (contrato AsyncAPI)
3. Sube el archivo a **S3** (almacenamiento)
4. Devuelve un **link de descarga** del YAML

**Respuesta:**
```json
{
  "status": "success",
  "link_download": "http://coe:7000/.../ev-snd-demo-test-v1.yaml?..."
}
```

**Resultado:** Tienes un contrato AsyncAPI YAML listo para usar.

---

### **Paso 2: Generar Adaptadores (Librerías Java)** 🔄 (Siguiente paso)

**Endpoint:** `POST /generate-adapter`

**Qué hace:**
1. **Genera el AsyncAPI YAML** (igual que el paso 1)
2. **Genera el ambiente de eventos** (event environment)
   - Crea archivos `.curl.txt` con ejemplos de payloads
   - Crea `topics.txt` con la lista de tópicos
3. **Genera los adaptadores Java/Spring Boot:**
   - **Producer Adapter:** Librería para enviar mensajes a Kafka
   - **Consumer Adapter:** Librería para recibir mensajes de Kafka
4. **Genera instaladores** (archivos ZIP para desplegar)
5. Devuelve un **link de descarga** del instalador

**Respuesta:**
```json
{
  "status": "success",
  "link_download": "ruta/al/installer.zip"
}
```

**Resultado:** Tienes una librería Java/Spring Boot lista para usar en tu proyecto.

---

## 📦 ¿Qué se Genera en el Paso 2?

### 1. **Event Environment**
- Archivos `.curl.txt` con ejemplos de payloads para probar
- Archivo `topics.txt` con la lista de tópicos de Kafka

### 2. **Producer Adapter** (si `tipoAsyncApi: "producer"`)
Librería Java que incluye:
- **ProducerConfig.java** - Configuración de Kafka Producer
- **pom.xml** - Dependencias Maven
- **application.properties** - Configuración de Spring Boot
- **AutoConfiguration** - Configuración automática de Spring

**Uso:** Los desarrolladores pueden usar esta librería para enviar mensajes a Kafka.

### 3. **Consumer Adapter** (si `tipoAsyncApi: "consumer"`)
Librería Java que incluye:
- **ConsumerConfig.java** - Configuración de Kafka Consumer
- **Listener.java** - Clase para recibir mensajes
- **pom.xml** - Dependencias Maven
- **application.properties** - Configuración de Spring Boot
- **AutoConfiguration** - Configuración automática de Spring

**Uso:** Los desarrolladores pueden usar esta librería para recibir mensajes de Kafka.

### 3. **Installer**
- Archivo ZIP con todo lo necesario para desplegar la librería
- Script `install.sh` para instalación automática

---

## 🔄 Flujo Completo Visual

```
┌─────────────────────────────────────────────────────────────┐
│ 1. POST /async-apis                                         │
│    Input: JSON con especificación                          │
│    Output: AsyncAPI YAML (subido a S3)                     │
│    Resultado: Contrato AsyncAPI listo                       │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 2. POST /generate-adapter                                   │
│    Input: JSON con especificación + parámetros de build    │
│    Proceso:                                                 │
│    ├─ Genera AsyncAPI YAML                                 │
│    ├─ Genera Event Environment                             │
│    ├─ Genera Producer/Consumer Adapter (Java/Spring Boot)  │
│    └─ Genera Installer (ZIP)                               │
│    Output: Link de descarga del instalador                 │
│    Resultado: Librería Java lista para usar                │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 3. Desarrolladores usan la librería                         │
│    - Agregan la dependencia Maven                           │
│    - Configuran application.properties                      │
│    - Usan Producer/Consumer en su código                   │
└─────────────────────────────────────────────────────────────┘
```

---

## 📝 Endpoints Disponibles

### 1. **POST /async-apis**
**Propósito:** Solo generar el contrato AsyncAPI YAML

**Request Body:**
```json
{
  "unidad": "DEMO",
  "dominio": "TEST",
  "version": "1",
  "descripcion": "...",
  "tipoAsyncApi": "producer",
  "tipoEsquema": "AVRO",
  "ambientes": [...],
  "topicos": [...]
}
```

**Response:**
```json
{
  "status": "success",
  "link_download": "http://..."
}
```

---

### 2. **POST /generate-adapter**
**Propósito:** Generar el AsyncAPI + Adaptadores Java + Installer

**Request Body:**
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
  "unit": "DEMO"
}
```

**Response:**
```json
{
  "status": "success",
  "link_download": "ruta/al/installer.zip"
}
```

---

## 🎯 Casos de Uso

### Caso 1: Solo necesito el contrato AsyncAPI
**Usa:** `POST /async-apis`
- Para documentación
- Para compartir la especificación
- Para validar el contrato

### Caso 2: Necesito la librería Java lista para usar
**Usa:** `POST /generate-adapter`
- Para generar código Java/Spring Boot
- Para crear adaptadores producer/consumer
- Para tener todo listo para desplegar

---

## 🔧 Parámetros Importantes para `/generate-adapter`

- **`jdk`**: Versión de JDK ("17" o "21")
- **`springVersion`**: Versión de Spring Boot ("2.7.0", "3.0.0", etc.)
- **`adapterVersion`**: Versión del adaptador generado
- **`libraryVersion`**: Versión de la librería base
- **`environment`**: Ambiente de Kafka (debe coincidir con uno de `ambientes`)
- **`offline`**: Si es `true`, no requiere conexión a Schema Registry

---

## 📚 Archivos Generados

### Por `/async-apis`:
- `ev-snd-{unidad}-{dominio}-V{version}.yaml` (o `ev-rcv-...` para consumer)

### Por `/generate-adapter`:
- **Event Environment:**
  - `{topic}.curl.txt` - Ejemplos de payloads
  - `topics.txt` - Lista de tópicos
  
- **Producer/Consumer Adapter:**
  - Estructura completa de proyecto Maven
  - Código Java
  - Configuraciones Spring Boot
  
- **Installer:**
  - `installer.zip` - Todo empaquetado para desplegar

---

## 🚀 Próximos Pasos

1. **Probar `/async-apis`** ✅ (Ya funciona)
2. **Probar `/generate-adapter`** 🔄 (Siguiente paso)
3. **Usar la librería generada** en un proyecto Java

---

**¡El flujo completo te permite generar desde el contrato AsyncAPI hasta la librería Java lista para usar!** 🎉

