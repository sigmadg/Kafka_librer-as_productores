# Kafka Consumer - Verificar Mensajes

Consumer simple de Kafka para verificar que los mensajes se están produciendo correctamente desde el proyecto `ms-neto-simple-producer-dotnet-with-library`.

## 📋 Configuración

El consumer está configurado para consumir del tópico:
- **Tópico**: `TP-DEMO-TEST-V1-DEMO-ADD`
- **Bootstrap Servers**: `localhost:9092`
- **Group ID**: `test-consumer-group`

Puedes modificar estos valores en `appsettings.json`.

## 🚀 Uso

### Compilar

```bash
cd kafka-consumer
dotnet build
```

### Ejecutar

```bash
dotnet run
```

O desde el directorio raíz:

```bash
cd kafka-consumer
dotnet run
```

### Detener

Presiona `Ctrl+C` para detener el consumer.

## 📊 Salida

El consumer mostrará:
- Información de cada mensaje recibido
- Key del mensaje
- Topic, Partition, Offset
- Timestamp
- Valor del mensaje (JSON)

## ⚙️ Configuración Avanzada

Edita `appsettings.json` para cambiar:
- `BootstrapServers`: Dirección de Kafka
- `Topic`: Tópico a consumir
- `GroupId`: ID del grupo de consumidores
- `AutoOffsetReset`: `earliest` (desde el inicio) o `latest` (solo nuevos)

## 🔍 Verificar que Kafka está Ejecutándose

```bash
# Verificar que Kafka está en el puerto 9092
netstat -tuln | grep 9092
# O
ss -tuln | grep 9092
```

## 📝 Notas

- El consumer consume mensajes como strings (no deserializa Avro)
- Para deserializar Avro, necesitarías agregar el Schema Registry
- Este consumer es solo para verificar que los mensajes se están produciendo

