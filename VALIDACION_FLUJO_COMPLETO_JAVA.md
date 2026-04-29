# Validación del Flujo Completo de Librerías Java (Producer y Consumer Separados)

Este documento describe cómo configurar y ejecutar los proyectos `proyecto-prueba-producer-java` y `proyecto-prueba-consumer-java` para validar el flujo completo de mensajes a través de Kafka, utilizando las librerías Java `core-secure-producer-jdk-17`, `core-secure-consumer-jdk-21` y `library-data-streaming-commons`.

## Estructura de Proyectos

```
librerias/
├── proyecto-prueba-producer-java/
│   ├── pom.xml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/gs/ftt/proyecto/prueba/producer/
│   │   │   │       ├── ProyectoPruebaProducerApplication.java
│   │   │   │       ├── services/
│   │   │   │       │   └── ProducerService.java
│   │   │   │       └── handlers/
│   │   │   │           ├── CustomErrorHandler.java
│   │   │   │           └── CustomSuccessHandler.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   ├── EJECUTAR.sh
│   └── README.md
├── proyecto-prueba-consumer-java/
│   ├── pom.xml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/gs/ftt/proyecto/prueba/consumer/
│   │   │   │       ├── ProyectoPruebaConsumerApplication.java
│   │   │   │       ├── MessageHandler.java
│   │   │   │       └── handlers/
│   │   │   │           └── CustomErrorConsumerHandler.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   ├── EJECUTAR.sh
│   └── README.md
├── docker-compose.yml  # Para iniciar Kafka
├── iniciar-kafka.sh    # Script para iniciar Kafka
├── detener-kafka.sh    # Script para detener Kafka
└── COMO_EJECUTAR_KAFKA.md # Guía para ejecutar Kafka
```

## Requisitos

- Java 17+ (para Producer)
- Java 21+ (para Consumer)
- Maven 3.6+
- Docker y Docker Compose (para ejecutar Kafka fácilmente)
- Un broker Kafka ejecutándose en `localhost:9092`
- El topic `demo-topic` creado en Kafka
- Acceso al repositorio Maven de las librerías (Artifactory o instalación local)

## Pasos para la Validación

Sigue estos pasos en orden para validar el flujo completo:

### Paso 1: Instalar las Librerías en el Repositorio Local (si es necesario)

Si las librerías no están disponibles en el repositorio Maven configurado, puedes instalarlas localmente:

```bash
# Instalar core-secure-producer
cd /home/sigmadg/Documentos/librerias/core-secure-producer/core-secure-producer-jdk-17-1.0.5
mvn clean install

# Instalar core-secure-consumer
cd /home/sigmadg/Documentos/librerias/core-secure-consumer/core-secure-consumer-jdk-21-1.0.4
mvn clean install

# Instalar library-data-streaming-commons
cd /home/sigmadg/Documentos/librerias/library-data-streaming-commons/library-data-streaming-commons-jdk-21-1.0.3
mvn clean install

# Instalar library-cipher
cd /home/sigmadg/Documentos/librerias/library-cipher/library-cipher-java-main
mvn clean install
```

### Paso 2: Iniciar Kafka y Zookeeper

Asegúrate de que Docker esté instalado y ejecutándose. Luego, desde el directorio `librerias`:

```bash
cd /home/sigmadg/Documentos/librerias
./iniciar-kafka.sh
```

Este script iniciará Kafka en `localhost:9092`. Espera a que Kafka esté completamente levantado antes de continuar (el script te lo indicará).

### Paso 3: Crear el Topic `demo-topic` (si no existe)

Puedes crear el topic manualmente si es necesario. Si usas la configuración por defecto de Kafka con Docker Compose, el topic se creará automáticamente cuando el productor intente enviar mensajes. Sin embargo, si tienes problemas, puedes crearlo explícitamente.

### Paso 4: Iniciar el Consumer

Abre una **nueva terminal** y navega al directorio del proyecto consumer:

```bash
cd /home/sigmadg/Documentos/librerias/proyecto-prueba-consumer-java
mvn clean spring-boot:run
```

O usa el script:
```bash
./EJECUTAR.sh
```

El consumer se iniciará y esperará mensajes en el topic `demo-topic`. Deberías ver mensajes de log indicando que el worker del consumer ha sido creado y que la aplicación ha iniciado.

### Paso 5: Iniciar el Producer

Abre otra **nueva terminal** y navega al directorio del proyecto producer:

```bash
cd /home/sigmadg/Documentos/librerias/proyecto-prueba-producer-java
mvn clean spring-boot:run
```

O usa el script:
```bash
./EJECUTAR.sh
```

El producer se iniciará y comenzará a enviar mensajes de prueba al topic `demo-topic` cada 10 segundos.

### Paso 6: Observar el Flujo

- **En la terminal del Producer:** Verás mensajes de log indicando que los mensajes se están enviando (`📤 Enviando mensaje #X...`) y que el `CustomSuccessHandler` está registrando los éxitos (`✅ ÉXITO EN PRODUCER...`). Si hay errores, el `CustomErrorHandler` los registrará.
- **En la terminal del Consumer:** Verás mensajes de log indicando que los mensajes se están recibiendo (`📨 Mensaje #X recibido...`) y que el `MessageHandler` los está procesando (`✅ Mensaje #X procesado exitosamente`). Si hay errores de procesamiento, el `CustomErrorConsumerHandler` los registrará.

### Paso 7: Detener los Servicios

Cuando hayas terminado de validar el flujo:
1. Detén el Producer (Ctrl+C en su terminal).
2. Detén el Consumer (Ctrl+C en su terminal).
3. Detén Kafka (desde el directorio `librerias`):
   ```bash
   cd /home/sigmadg/Documentos/librerias
   ./detener-kafka.sh
   ```

## Funcionalidades Demostradas

- **CoreSecureProducer (Java):**
  - Envío periódico de mensajes de prueba.
  - Uso de `CustomErrorHandler` y `CustomSuccessHandler`.
  - Configuración de Circuit Breaker.
  - Configuración avanzada de Kafka (compresión, acks, idempotencia).
  - Autoconfiguración mediante Spring Boot.

- **CoreSecureConsumer (Java):**
  - Recepción y procesamiento automático de mensajes.
  - Uso de `MessageHandler` para lógica de negocio.
  - Uso de `CustomErrorConsumerHandler` para manejo de errores.
  - Lógica de reintentos.
  - Autoconfiguración mediante Spring Boot.

- **LibraryDataStreamingCommons (Java):**
  - Uso de `ConnectionProperties`, `ErrorUtil`, `PropertiesUtil`.

Este setup permite una validación completa de la integración y funcionalidad de las librerías Java en un entorno de microservicios separados.

## Notas Importantes

- Asegúrate de que las librerías estén disponibles en el repositorio Maven configurado o instaladas localmente.
- El Producer requiere Java 17+ y el Consumer requiere Java 21+.
- Los proyectos usan Spring Boot 3.2.3 con autoconfiguración automática de las librerías.

