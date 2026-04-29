# Validación del Flujo Completo - Producer y Consumer Separados

Este documento explica cómo validar el flujo completo de mensajería Kafka usando los proyectos separados de Producer y Consumer.

## 📋 Estructura de Proyectos

```
librerias/
├── proyecto-prueba-producer/     # Aplicación que SOLO produce mensajes
│   └── ProyectoPruebaProducer/
│       ├── Services/
│       │   └── ProducerService.cs
│       └── Handlers/
│           ├── CustomErrorHandler.cs
│           └── CustomSuccessHandler.cs
│
└── proyecto-prueba-consumer/     # Aplicación que SOLO consume mensajes
    └── ProyectoPruebaConsumer/
        ├── MessageHandler.cs
        └── Handlers/
            └── CustomErrorConsumerHandler.cs
```

## 🎯 Objetivo

Validar que:
1. El **Producer** envía mensajes correctamente a Kafka
2. El **Consumer** recibe y procesa los mensajes automáticamente
3. Todos los handlers (error, success) funcionan correctamente
4. El Circuit Breaker funciona en el Producer
5. El Retry Logic funciona en el Consumer

## 🚀 Pasos para Validar

### Paso 1: Asegurar que Kafka está ejecutándose

```bash
# Verificar que Kafka está en localhost:9092
# Si no está, inicia Kafka antes de continuar
```

### Paso 2: Iniciar el Consumer (Terminal 1)

```bash
cd proyecto-prueba-consumer
dotnet run --project ProyectoPruebaConsumer/ProyectoPruebaConsumer.csproj
```

**Salida esperada:**
```
========================================
PROYECTO PRUEBA - CONSUMER
========================================
Iniciando Consumer...
  - Procesará mensajes automáticamente del topic 'demo-topic'
  - Retry Logic: 3 reintentos configurados
  - Error Handler: Configurado
Presiona Ctrl+C para detener
```

El Consumer quedará esperando mensajes.

### Paso 3: Iniciar el Producer (Terminal 2)

En una **nueva terminal**:

```bash
cd proyecto-prueba-producer
dotnet run --project ProyectoPruebaProducer/ProyectoPruebaProducer.csproj
```

**Salida esperada:**
```
========================================
PROYECTO PRUEBA - PRODUCER
========================================
Iniciando Producer...
  - Enviará mensajes cada 10 segundos al topic 'demo-topic'
  - Circuit Breaker: Activo
  - Error Handler: Configurado
  - Success Handler: Configurado
```

### Paso 4: Observar el Flujo

**En el Producer (Terminal 2):**
```
📤 Enviando mensaje #1 con producer 'demo-producer'...
✅ Mensaje #1 enviado exitosamente - Folio: abc-123-def
[SUCCESS HANDLER] Mensaje enviado exitosamente - Folio: abc-123-def, Topic: demo-topic
```

**En el Consumer (Terminal 1):**
```
📨 Mensaje #1 recibido - Topic: demo-topic, Partition: 0, Offset: 0, Key: key-1
  Transaction ID: xyz-789-uvw
  Número de mensaje: 1
  Contenido: Mensaje de prueba #1 desde ProducerService
[MessageHandler] ✅ Mensaje #1 procesado exitosamente
```

## ✅ Validaciones a Realizar

### 1. Producer Envía Correctamente
- ✅ Ver mensaje "📤 Enviando mensaje #X"
- ✅ Ver mensaje "✅ Mensaje #X enviado exitosamente"
- ✅ Ver mensaje del Success Handler

### 2. Consumer Recibe Correctamente
- ✅ Ver mensaje "📨 Mensaje #X recibido"
- ✅ Ver información de Transaction ID
- ✅ Ver mensaje "✅ Mensaje #X procesado exitosamente"

### 3. Error Handling (Producer)
- Si hay un error de conexión, deberías ver:
  ```
  ❌ ERROR EN PRODUCER - ID: ..., Topic: ..., Error: ...
  [ERROR HANDLER] Mensaje fallido - Folio: ...
  ```

### 4. Error Handling (Consumer)
- Si el procesamiento falla, deberías ver:
  ```
  ❌ ERROR EN CONSUMER - Topic: ..., Records: ..., Error: ...
  [ERROR CONSUMER HANDLER] Error procesando mensajes del topic: ...
  ```

### 5. Circuit Breaker
- Si hay múltiples fallos consecutivos, el Circuit Breaker debería abrirse
- Los mensajes fallidos deberían ser manejados por el Error Handler

### 6. Retry Logic
- Si un mensaje falla, el Consumer debería reintentar hasta 3 veces
- Después de los reintentos, se llama al Error Handler

## 🔍 Verificación de Mensajes

Cada mensaje enviado contiene:
```json
{
  "transaction": {
    "id": "guid",
    "dateTime": "2024-12-04 11:30:00",
    "name": "DemoEvent",
    "action": "Process"
  },
  "data": {
    "messageNumber": 1,
    "message": "Mensaje de prueba #1 desde ProducerService",
    "timestamp": "2024-12-04T11:30:00Z",
    "source": "proyecto-prueba-producer",
    "features": {
      "circuitBreaker": "Activo",
      "errorHandling": "Configurado",
      "successHandling": "Configurado",
      "encryption": "Disponible"
    }
  }
}
```

El Consumer debería poder deserializar y mostrar toda esta información.

## 📊 Flujo Completo Validado

Cuando todo funciona correctamente:

1. **Producer** envía mensaje → Kafka
2. **Kafka** almacena el mensaje en el topic `demo-topic`
3. **Consumer** recibe el mensaje automáticamente
4. **MessageHandler** procesa el mensaje
5. **Success Handler** (Producer) confirma el envío
6. **Error Handler** (Consumer) maneja errores si los hay

## 🛠️ Troubleshooting

### El Consumer no recibe mensajes
- Verifica que Kafka está ejecutándose
- Verifica que el topic `demo-topic` existe
- Verifica que el Consumer está suscrito al topic correcto
- Verifica los logs del Consumer

### El Producer no puede enviar
- Verifica que Kafka está ejecutándose
- Verifica la configuración de `BootstrapServers`
- Verifica los logs del Producer
- Revisa el Error Handler para ver qué error específico ocurre

### Los mensajes no se procesan
- Verifica que el `MessageHandler` está registrado correctamente
- Verifica que el método `HandleMessage` retorna `true`
- Revisa los logs del Consumer para ver errores de deserialización

## 🎉 Resultado Esperado

Al finalizar la validación, deberías ver:

- ✅ Producer enviando mensajes cada 10 segundos
- ✅ Consumer recibiendo y procesando mensajes automáticamente
- ✅ Success Handler confirmando envíos exitosos
- ✅ Error Handlers manejando errores correctamente
- ✅ Circuit Breaker funcionando (si hay errores)
- ✅ Retry Logic funcionando (si hay errores de procesamiento)

**¡Flujo completo validado!** 🚀

