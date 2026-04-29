# 📁 Estructura de Carpetas Generada por el Proyecto

## ✅ Sí, el proyecto genera una estructura completa de carpetas

El proyecto crea una **estructura de proyecto Maven completa** con todas las carpetas necesarias para una librería Java/Spring Boot.

---

## 🏗️ Estructura Completa Generada

### **Ubicación Base**
```
output/
  └── library-{tipo}-{unidad}-{dominio}/
```

**Ejemplo:**
```
output/
  └── library-producer-credito-balances-globales/
```

---

## 📂 Estructura Detallada

### **1. Estructura Principal (Maven Standard)**

```
library-producer-credito-balances-globales/
├── pom.xml                                    # Archivo de configuración Maven
├── readme.md                                  # Documentación del proyecto
├── src/
│   └── main/
│       ├── java/                              # Código fuente Java
│       │   └── com/
│       │       └── gs/
│       │           └── ftt/
│       │               └── producer/         # Base package para producer
│       │                   └── credito/       # Unidad de negocio
│       │                       └── balancesglobales/  # Dominio
│       │                           └── autoconfig/    # Configuración
│       │                               └── CreditoBalancesGlobalesSecureProducerAutoconfigure.java
│       │                           └── v1/            # Versión
│       │                               └── model/      # Modelos Avro generados
│       │                                   └── funcionalidaddeltopico/
│       │                                       └── add/
│       │                                           └── FuncionalidadDelTopicoAdd.java
│       └── resources/                        # Recursos (configuraciones)
│           ├── credito-balances-globales-producer-config.properties
│           ├── credito-balances-globales-producer-custom-config.yml
│           └── META-INF/
│               └── spring/
│                   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
└── target/                                    # Directorio de compilación (generado por Maven)
    ├── classes/                               # Clases compiladas
    ├── library-producer-credito-balances-globales-0.0.1.jar
    └── ...
```

---

## 📦 Estructura por Tipo de Adaptador

### **PRODUCER (Enviar mensajes a Kafka)**

```
library-producer-{unidad}-{dominio}/
├── pom.xml
├── readme.md
├── src/
│   └── main/
│       ├── java/
│       │   └── com/gs/ftt/producer/
│       │       └── {unidad}/                    # Ej: credito/
│       │           └── {dominio}/               # Ej: balancesglobales/
│       │               ├── autoconfig/          # ⚙️ Configuración automática
│       │               │   └── {Unidad}{Dominio}SecureProducerAutoconfigure.java
│       │               └── v{version}/          # Ej: v1/
│       │                   └── model/          # 📦 Modelos Avro
│       │                       └── {topico}/    # Por cada tópico
│       │                           └── {accion}/
│       │                               └── {Topico}{Accion}.java
│       └── resources/
│           ├── {unidad}-{dominio}-producer-config.properties  # ⚙️ Configuración de beans
│           ├── {unidad}-{dominio}-producer-custom-config.yml  # ⚙️ Configuración personalizada
│           └── META-INF/
│               └── spring/
│                   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
└── target/
    └── library-producer-{unidad}-{dominio}-{version}.jar
```

**Ejemplo Real:**
```
library-producer-credito-balances-globales/
├── pom.xml
├── readme.md
├── src/main/java/com/gs/ftt/producer/credito/balancesglobales/
│   ├── autoconfig/
│   │   └── CreditoBalancesGlobalesSecureProducerAutoconfigure.java
│   └── v1/model/funcionalidaddeltopico/add/
│       └── FuncionalidadDelTopicoAdd.java
└── src/main/resources/
    ├── credito-balances-globales-producer-config.properties
    ├── credito-balances-globales-producer-custom-config.yml
    └── META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

---

### **CONSUMER (Recibir mensajes de Kafka)**

```
library-consumer-{unidad}-{dominio}/
├── pom.xml
├── readme.md
├── src/
│   └── main/
│       ├── java/
│       │   └── com/gs/ftt/consumer/
│       │       └── {unidad}/                    # Ej: credito/
│       │           └── {dominio}/               # Ej: balancesglobales/
│       │               ├── autoconfig/          # ⚙️ Configuración automática
│       │               │   └── {Unidad}{Dominio}SecureConsumerAutoconfigure.java
│       │               ├── listeners/            # 👂 Listeners (solo consumer)
│       │               │   └── {Topico}Listener.java
│       │               └── v{version}/          # Ej: v1/
│       │                   └── model/           # 📦 Modelos Avro
│       │                       └── {topico}/    # Por cada tópico
│       │                           └── {accion}/
│       │                               └── {Topico}{Accion}.java
│       └── resources/
│           ├── {unidad}-{dominio}-consumer-config.properties  # ⚙️ Configuración de beans
│           ├── {unidad}-{dominio}-consumer-custom-config.yml   # ⚙️ Configuración personalizada
│           └── META-INF/
│               └── spring/
│                   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
└── target/
    └── library-consumer-{unidad}-{dominio}-{version}.jar
```

**Ejemplo Real:**
```
library-consumer-credito-balances-globales/
├── pom.xml
├── readme.md
├── src/main/java/com/gs/ftt/consumer/credito/balancesglobales/
│   ├── autoconfig/
│   │   └── CreditoBalancesGlobalesSecureConsumerAutoconfigure.java
│   ├── listeners/
│   │   └── FuncionalidadDelTopicoListener.java
│   └── v1/model/funcionalidaddeltopico/add/
│       └── FuncionalidadDelTopicoAdd.java
└── src/main/resources/
    ├── credito-balances-globales-consumer-config.properties
    ├── credito-balances-globales-consumer-custom-config.yml
    └── META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

---

## 📋 Detalle de Carpetas y Archivos

### **📁 `/src/main/java/`** - Código Fuente Java

#### **Paquete Base:**
- **Producer:** `com.gs.ftt.producer.{unidad}.{dominio}`
- **Consumer:** `com.gs.ftt.consumer.{unidad}.{dominio}`

#### **Subcarpetas Generadas:**

1. **`autoconfig/`** - Configuración Automática de Spring Boot
   - Contiene la clase de autoconfiguración
   - Se registra automáticamente con Spring Boot

2. **`listeners/`** - Solo para Consumer
   - Contiene las clases Listener para recibir mensajes
   - Una clase por cada tópico

3. **`v{version}/model/`** - Modelos de Datos Avro
   - Clases Java generadas desde esquemas Avro
   - Estructura: `v{version}/model/{topico}/{accion}/{Clase}.java`

---

### **📁 `/src/main/resources/`** - Recursos y Configuraciones

1. **`{unidad}-{dominio}-{tipo}-config.properties`**
   - Configuración de beans de Kafka
   - Tópicos y grupos de consumidores
   - Propiedades de seguridad

2. **`{unidad}-{dominio}-{tipo}-custom-config.yml`**
   - Configuración personalizada YAML
   - Valores por defecto

3. **`META-INF/spring/`** - Metadatos de Spring Boot
   - **Spring Boot 3.x:** `org.springframework.boot.autoconfigure.AutoConfiguration.imports`
   - **Spring Boot 2.x:** `spring.factories`
   - Registra la autoconfiguración

---

### **📁 `/target/`** - Directorio de Compilación (Maven)

Generado automáticamente por Maven al compilar:

```
target/
├── classes/                                    # Clases compiladas (.class)
├── generated-sources/                          # Código generado
├── library-{tipo}-{unidad}-{dominio}-{version}.jar  # JAR final
└── maven-status/                               # Estado de compilación
```

---

## 🔍 Ejemplo Completo Real

Para un request con:
- `unidad: "CREDITO"`
- `dominio: "BALANCES-GLOBALES"`
- `tipoAsyncApi: "producer"`
- `version: "1.0.0"`

**Estructura generada:**

```
output/
└── library-producer-credito-balances-globales/
    ├── pom.xml
    ├── readme.md
    ├── src/
    │   └── main/
    │       ├── java/
    │       │   └── com/
    │       │       └── gs/
    │       │           └── ftt/
    │       │               └── producer/
    │       │                   └── credito/
    │       │                       └── balancesglobales/
    │       │                           ├── autoconfig/
    │       │                           │   └── CreditoBalancesGlobalesSecureProducerAutoconfigure.java
    │       │                           └── v1/
    │       │                               └── model/
    │       │                                   └── funcionalidaddeltopico/
    │       │                                       └── add/
    │       │                                           └── FuncionalidadDelTopicoAdd.java
    │       └── resources/
    │           ├── credito-balances-globales-producer-config.properties
    │           ├── credito-balances-globales-producer-custom-config.yml
    │           └── META-INF/
    │               └── spring/
    │                   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    └── target/
        ├── classes/
        │   └── com/gs/ftt/producer/credito/balancesglobales/...
        └── library-producer-credito-balances-globales-0.0.1.jar
```

---

## 📝 Reglas de Nomenclatura

### **Nombres de Carpetas:**
- **Unidad y Dominio:** Convertidos a lowercase, espacios reemplazados por guiones
- **Ejemplo:** `"CREDITO"` → `credito`, `"BALANCES-GLOBALES"` → `balances-globales`

### **Nombres de Paquetes Java:**
- **Base:** `com.gs.ftt.{tipo}.{unidad}.{dominio}`
- **Ejemplo:** `com.gs.ftt.producer.credito.balancesglobales`

### **Nombres de Clases:**
- **Autoconfig:** `{Unidad}{Dominio}Secure{Tipo}Autoconfigure`
- **Ejemplo:** `CreditoBalancesGlobalesSecureProducerAutoconfigure`
- **Modelos:** `{Topico}{Accion}` (CamelCase)
- **Ejemplo:** `FuncionalidadDelTopicoAdd`

---

## 🎯 Características de la Estructura

### ✅ **Estructura Maven Estándar**
- Sigue las convenciones de Maven
- Compatible con IDEs (IntelliJ, Eclipse, VS Code)
- Lista para compilar con `mvn clean install`

### ✅ **Estructura Spring Boot**
- Autoconfiguración automática
- Compatible con Spring Boot 2.x y 3.x
- Lista para usar como dependencia

### ✅ **Organización por Versión**
- Modelos organizados por versión (`v1/`, `v2/`, etc.)
- Permite múltiples versiones en el mismo proyecto

### ✅ **Separación de Responsabilidades**
- `autoconfig/` - Configuración
- `listeners/` - Lógica de negocio (solo consumer)
- `model/` - Modelos de datos

---

## 📊 Resumen

**El proyecto genera:**
- ✅ Estructura completa de proyecto Maven
- ✅ Carpetas organizadas por paquetes Java
- ✅ Archivos de configuración
- ✅ Código fuente Java
- ✅ Metadatos de Spring Boot
- ✅ JAR compilado listo para usar

**Todo esto se genera automáticamente desde un simple JSON de especificación.**

---

## 🔍 Verificar la Estructura Generada

```bash
# Ver estructura completa
tree output/library-producer-credito-balances-globales/

# O con find
find output/library-producer-credito-balances-globales -type d

# Ver archivos generados
find output/library-producer-credito-balances-globales -type f
```

---

**¡Sí, el proyecto genera una estructura de carpetas completa y lista para usar!** 📁✨

