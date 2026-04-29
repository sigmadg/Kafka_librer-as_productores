# 📚 Guía Paso a Paso: ¿Qué Hace Este Proyecto?

## 🎯 Propósito del Proyecto

Este proyecto es un **generador automático de librerías Java/Spring Boot** para trabajar con Kafka. Toma una especificación en JSON y genera:

1. **Contratos AsyncAPI** (documentación del API)
2. **Librerías Java completas** (Producer o Consumer para Kafka)
3. **Instaladores** (archivos ZIP listos para desplegar)

---

## 🔄 Flujo Completo Paso a Paso

### **ENDPOINT 1: `/async-apis`** - Generar Solo el Contrato

#### Paso 1.1: Recibe el Request
```
POST /ftt/specs-generator/v1/async-apis
Content-Type: application/json
```

**Input:** JSON con la especificación del contrato
```json
{
  "unidad": "CREDITO",
  "dominio": "BALANCES-GLOBALES",
  "version": "1.0.0",
  "tipoAsyncApi": "producer",
  "tipoEsquema": "AVRO",
  "ambientes": [...],
  "topicos": [...]
}
```

#### Paso 1.2: Valida el Request
- ✅ Verifica que todos los campos requeridos estén presentes
- ✅ Valida el formato de los datos
- ✅ Verifica que los tipos sean correctos

#### Paso 1.3: Genera el Contrato AsyncAPI YAML
- 📝 Usa plantillas Mustache para generar el YAML
- 🔄 Convierte el JSON a formato AsyncAPI estándar
- 📋 Incluye información de:
  - Servidores Kafka
  - Tópicos
  - Esquemas de mensajes
  - Seguridad
  - Operaciones (publish/subscribe)

#### Paso 1.4: Genera los Esquemas Avro
- 🔍 Analiza el `payloadOperacion` (ejemplo JSON del mensaje)
- 📐 Genera esquemas Avro automáticamente
- 🔧 Convierte propiedades a tipos Avro

#### Paso 1.5: Sube a S3
- ☁️ Guarda el archivo YAML en S3
- 🔗 Genera una URL de descarga con expiración
- 🗑️ Elimina el archivo temporal local

#### Paso 1.6: Retorna la Respuesta
```json
{
  "status": "success",
  "link_download": "http://coe:7000/.../ev-snd-credito-balances-globales-v1.yaml?..."
}
```

**Resultado:** Tienes un contrato AsyncAPI YAML listo para documentar tu API.

---

### **ENDPOINT 2: `/generate-adapter`** - Generar Librería Completa

Este es el endpoint más completo. Te explico paso a paso:

#### **FASE 1: Validación y Preparación**

##### Paso 2.1: Recibe el Request
```
POST /ftt/specs-generator/v1/generate-adapter
Content-Type: application/json
x-idioma: es
```

**Input:** JSON completo con especificación + parámetros de build
```json
{
  "asyncApiData": {
    "unidad": "CREDITO",
    "dominio": "BALANCES-GLOBALES",
    "tipoAsyncApi": "producer",
    ...
  },
  "jdk": "21",
  "springVersion": "3",
  "adapterVersion": "0.0.1",
  "offline": true,
  ...
}
```

##### Paso 2.2: Valida el Request Completo
- ✅ Valida `BuildAdapterRequest` (campos de nivel superior)
- ✅ Valida `AsyncApiRequest` (datos del contrato)
- ✅ Para **consumer**, valida que los tópicos tengan `unit`, `domain`, `version`
- ✅ Verifica que el `environment` coincida con uno de los ambientes

##### Paso 2.3: Procesa Parámetros
- 🔢 Extrae la versión mayor de Spring (`"3.0.0"` → `3`)
- 📦 Prepara nombres: `unit` y `domain` en formato kebab-case
- 🎯 Determina si es producer o consumer

---

#### **FASE 2: Generación del Contrato AsyncAPI**

##### Paso 2.4: Genera el AsyncAPI YAML
- 📝 Usa el mismo proceso que `/async-apis`
- 🔄 Genera el YAML completo con todos los detalles
- 💾 Guarda el YAML en memoria para usarlo en los siguientes pasos

**Archivo generado:** `ev-snd-credito-balances-globales-v1.yaml` (o `ev-rcv-...` para consumer)

---

#### **FASE 3: Generación del Event Environment**

##### Paso 2.5: Genera Archivos de Ejemplo
- 📄 Crea archivos `.curl.txt` con ejemplos de payloads para cada tópico
- 📋 Crea `topics.txt` con la lista de todos los tópicos
- 🧪 Estos archivos sirven para probar los mensajes

**Archivos generados:**
```
output/
  ├── TP-CREDITO-BALANCES-GLOBALES-V1-FUNCIONALIDAD-DEL-TOPICO-ADD.curl.txt
  └── topics.txt
```

---

#### **FASE 4: Generación de la Librería Java**

##### Paso 2.6: Construye los Nombres de Tópicos
- **Para Producer:**
  - Usa `unidad` y `dominio` del nivel superior
  - Formato: `TP-{unidad}-{dominio}-V{version}-{nombre}-{accion}`
  - Ejemplo: `TP-CREDITO-BALANCES-GLOBALES-V1-FUNCIONALIDAD-DEL-TOPICO-ADD`

- **Para Consumer:**
  - Usa `unit`, `domain` y `version` de cada tópico
  - Formato: `TP-{unit}-{domain}-V{version}-{nombre}-{accion}`
  - Ejemplo: `TP-CREDITO-BALANCES-GLOBALES-V1-FUNCIONALIDAD-DEL-TOPICO-READ`

##### Paso 2.7: Crea la Estructura del Proyecto
- 📁 Crea directorios: `src/main/java`, `src/main/resources`
- 📦 Genera el `pom.xml` con todas las dependencias
- 🏗️ Estructura Maven estándar

**Directorio creado:**
```
output/library-producer-credito-balances-globales/
  ├── pom.xml
  ├── src/
  │   ├── main/
  │   │   ├── java/
  │   │   └── resources/
```

##### Paso 2.8: Descarga/Genera Esquemas Avro

**Si `offline: false`:**
- 🔌 Intenta conectarse al Schema Registry
- 📥 Descarga los esquemas Avro desde el Schema Registry
- 💾 Guarda los esquemas en `output/schemas/`

**Si `offline: true` (recomendado):**
- 📝 Genera los esquemas desde el `payloadOperacion`
- 🔄 Convierte el JSON de ejemplo a esquema Avro
- 💾 Guarda los esquemas en `output/schemas/`

**Archivos generados:**
```
output/schemas/
  ├── {topic}-value.avsc
  └── {topic}-operation.avsc
```

##### Paso 2.9: Compila los Esquemas Avro a Java
- ☕ Usa `avro-tools` para compilar los esquemas `.avsc` a clases Java
- 📦 Genera clases Java con los modelos de datos
- 🎯 Crea las clases en el paquete correspondiente

**Clases generadas:**
```java
com.gs.ftt.producer.credito.balancesglobales.v1.model.funcionalidaddeltopico.add.FuncionalidadDelTopicoAdd
```

##### Paso 2.10: Genera el Código Java del Adaptador

**Para Producer:**
- ⚙️ Genera `ProducerConfig.java` - Configuración de Kafka Producer
- 🔧 Genera beans de configuración en `application.properties`
- 🎨 Crea la clase de autoconfiguración de Spring Boot
- 📝 Genera `spring.factories` o `AutoConfiguration.imports`

**Para Consumer:**
- ⚙️ Genera `ConsumerConfig.java` - Configuración de Kafka Consumer
- 👂 Genera `Listener.java` - Clase para recibir mensajes
- 🔧 Genera beans de configuración en `application.properties`
- 🎨 Crea la clase de autoconfiguración de Spring Boot
- 📝 Genera `spring.factories` o `AutoConfiguration.imports`

**Archivos generados:**
```
output/library-producer-credito-balances-globales/
  ├── src/main/java/
  │   └── com/gs/ftt/producer/credito/balancesglobales/
  │       ├── config/
  │       │   └── CreditoBalancesGlobalesSecureProducerAutoconfigure.java
  │       └── v1/model/... (clases Avro generadas)
  └── src/main/resources/
      ├── credito-balances-globales-producer-config.properties
      └── org/springframework/boot/autoconfigure/AutoConfiguration.imports
```

##### Paso 2.11: Compila el Proyecto con Maven
- 🔨 Ejecuta `mvn clean compile install`
- 📦 Genera el JAR en `target/`
- ✅ Verifica que la compilación sea exitosa

**Archivo generado:**
```
output/library-producer-credito-balances-globales/target/
  └── library-producer-credito-balances-globales-0.0.1.jar
```

---

#### **FASE 5: Generación del Instalador**

##### Paso 2.12: Copia los JARs al Directorio Temporal
- 📋 Busca el JAR compilado en `output/library-.../target/`
- 📋 Busca el POM en `output/library-.../pom.xml`
- 📁 Copia ambos a `/tmp/installer/`

**Archivos copiados:**
```
/tmp/installer/
  ├── library-producer-credito-balances-globales-0.0.1.jar
  └── library-producer-credito-balances-globales-0.0.1.pom
```

##### Paso 2.13: Genera el Script de Instalación
- 📝 Crea `install.sh` con comandos Maven para instalar la librería
- 🔧 El script instala el JAR en el repositorio Maven local (`~/.m2/repository`)

**Script generado:**
```bash
#!/bin/bash
mvn install:install-file -Dfile=library-producer-credito-balances-globales-0.0.1.jar \
  -DpomFile=library-producer-credito-balances-globales-0.0.1.pom
```

##### Paso 2.14: Crea el Archivo ZIP
- 📦 Empaqueta JAR, POM y `install.sh` en un ZIP
- 📁 Guarda el ZIP en el directorio de salida configurado

**Archivo generado:**
```
output/installer-credito-balances-globales.zip
  ├── library-producer-credito-balances-globales-0.0.1.jar
  ├── library-producer-credito-balances-globales-0.0.1.pom
  └── install.sh
```

##### Paso 2.15: Sube el ZIP a S3
- ☁️ Sube el instalador a S3
- 🔗 Genera una URL de descarga con expiración
- 🗑️ Limpia archivos temporales

##### Paso 2.16: Retorna la Respuesta
```json
{
  "status": "success",
  "link_download": "http://coe:7000/.../installer-credito-balances-globales.zip?..."
}
```

---

## 📊 Resumen Visual del Flujo

```
┌─────────────────────────────────────────────────────────────┐
│ 1. REQUEST LLEGA                                            │
│    POST /generate-adapter                                   │
│    JSON con especificación + parámetros                     │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 2. VALIDACIÓN                                               │
│    ✅ Campos requeridos                                     │
│    ✅ Tipos correctos                                       │
│    ✅ Consumer: unit/domain/version en tópicos              │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 3. GENERA ASYNCAPI YAML                                     │
│    📝 Plantillas Mustache                                   │
│    📐 Esquemas Avro                                         │
│    💾 Guarda en memoria                                     │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 4. GENERA EVENT ENVIRONMENT                                 │
│    📄 Archivos .curl.txt                                    │
│    📋 topics.txt                                            │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 5. GENERA ESTRUCTURA DEL PROYECTO                           │
│    📁 Directorios Maven                                     │
│    📦 pom.xml                                               │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 6. GENERA/DESCARGA ESQUEMAS AVRO                            │
│    🔌 Schema Registry (si offline: false)                   │
│    📝 Desde payloadOperacion (si offline: true)             │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 7. COMPILA ESQUEMAS AVRO A JAVA                             │
│    ☕ avro-tools                                             │
│    📦 Clases Java generadas                                 │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 8. GENERA CÓDIGO JAVA DEL ADAPTADOR                         │
│    ⚙️ ProducerConfig / ConsumerConfig                        │
│    🔧 application.properties                                │
│    🎨 AutoConfiguration                                     │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 9. COMPILA CON MAVEN                                        │
│    🔨 mvn clean compile install                             │
│    📦 Genera JAR                                            │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 10. GENERA INSTALADOR                                       │
│     📋 Copia JAR y POM                                      │
│     📝 Genera install.sh                                    │
│     📦 Crea ZIP                                             │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 11. SUBE A S3 Y RETORNA                                     │
│     ☁️ Sube ZIP a S3                                        │
│     🔗 URL de descarga                                      │
│     ✅ Respuesta exitosa                                    │
└─────────────────────────────────────────────────────────────┘
```

---

## 📦 Archivos Finales Generados

### Por `/async-apis`:
- ✅ `ev-snd-{unidad}-{dominio}-V{version}.yaml` (en S3)

### Por `/generate-adapter`:
- ✅ **Event Environment:**
  - `{topic}.curl.txt` - Ejemplos de payloads
  - `topics.txt` - Lista de tópicos

- ✅ **Librería Java:**
  - Estructura completa de proyecto Maven
  - Código Java compilado
  - JAR listo para usar

- ✅ **Instalador:**
  - `installer-{unit}-{domain}.zip` (en S3)
  - Contiene: JAR, POM, install.sh

---

## 🎯 Casos de Uso

### Caso 1: Solo Necesito Documentación
**Usa:** `POST /async-apis`
- Para documentar el contrato
- Para compartir la especificación
- Para validar el diseño

### Caso 2: Necesito la Librería Java
**Usa:** `POST /generate-adapter`
- Para generar código automáticamente
- Para crear adaptadores producer/consumer
- Para tener todo listo para usar en mi proyecto

---

## 💡 Puntos Clave

1. **El proyecto NO requiere Kafka corriendo** - Solo genera código
2. **Puede funcionar offline** - Usa `offline: true` para evitar Schema Registry
3. **Genera código completo** - No solo plantillas, código funcional
4. **Listo para usar** - La librería generada se puede usar directamente en proyectos Spring Boot

---

## 🔧 Configuración Importante

- **`folders.output`**: Donde se generan las librerías (`./output`)
- **`offline`**: Si es `true`, no requiere Schema Registry
- **`jdk`**: Versión de JDK ("17" o "21")
- **`springVersion`**: Versión de Spring Boot ("2" o "3")

---

**¡Este proyecto automatiza completamente la generación de librerías Java para Kafka desde una especificación JSON!** 🚀

