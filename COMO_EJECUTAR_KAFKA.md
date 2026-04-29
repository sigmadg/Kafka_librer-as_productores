# Cómo Ejecutar Kafka

Esta guía te muestra varias formas de ejecutar Kafka para probar los proyectos Producer y Consumer.

## 🐳 Opción 1: Docker Compose (RECOMENDADO - Más Fácil)

### Paso 1: Asegúrate de tener Docker instalado

```bash
# Verificar si Docker está instalado
docker --version

# Si no está instalado, instálalo:
# Ubuntu/Debian:
sudo apt-get update
sudo apt-get install docker.io docker-compose

# O descarga desde: https://docs.docker.com/get-docker/
```

### Paso 2: Iniciar Kafka

Desde el directorio `librerias`:

```bash
# Opción A: Usar el script (más fácil)
./iniciar-kafka.sh

# Opción B: Usar docker-compose directamente
docker-compose up -d

# Opción C: Si tienes docker compose (sin guión)
docker compose up -d
```

### Paso 3: Verificar que Kafka está ejecutándose

```bash
# Ver contenedores
docker ps

# Ver logs de Kafka
docker-compose logs -f kafka

# Verificar puerto
netstat -tuln | grep 9092
```

### Paso 4: Detener Kafka

```bash
# Opción A: Usar el script
./detener-kafka.sh

# Opción B: Usar docker-compose
docker-compose down
```

## 🐳 Opción 2: Docker Simple (Sin Docker Compose)

Si prefieres usar solo Docker:

```bash
# Iniciar Zookeeper
docker run -d \
  --name zookeeper \
  -p 2181:2181 \
  confluentinc/cp-zookeeper:7.5.0

# Iniciar Kafka
docker run -d \
  --name kafka \
  -p 9092:9092 \
  --link zookeeper:zookeeper \
  -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
  -e KAFKA_AUTO_CREATE_TOPICS_ENABLE=true \
  confluentinc/cp-kafka:7.5.0

# Detener
docker stop kafka zookeeper
docker rm kafka zookeeper
```

## 📦 Opción 3: Instalación Local de Kafka

### Paso 1: Descargar Kafka

```bash
# Descargar Kafka
wget https://downloads.apache.org/kafka/3.6.0/kafka_2.13-3.6.0.tgz

# Extraer
tar -xzf kafka_2.13-3.6.0.tgz
cd kafka_2.13-3.6.0
```

### Paso 2: Iniciar Zookeeper

```bash
# En una terminal
bin/zookeeper-server-start.sh config/zookeeper.properties
```

### Paso 3: Iniciar Kafka

```bash
# En otra terminal
bin/kafka-server-start.sh config/server.properties
```

### Paso 4: Verificar

```bash
# Listar topics
bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```

## ✅ Verificación Rápida

Una vez que Kafka esté ejecutándose, verifica la conexión:

```bash
# Opción 1: Con telnet
telnet localhost 9092

# Opción 2: Con nc (netcat)
nc -zv localhost 9092

# Opción 3: Con curl (si Kafka tiene HTTP endpoint)
curl http://localhost:9092
```

## 🎯 Flujo Completo de Prueba

1. **Iniciar Kafka:**
   ```bash
   cd librerias
   ./iniciar-kafka.sh
   ```

2. **Terminal 1 - Consumer:**
   ```bash
   cd proyecto-prueba-consumer
   dotnet run --project ProyectoPruebaConsumer/ProyectoPruebaConsumer.csproj
   ```

3. **Terminal 2 - Producer:**
   ```bash
   cd proyecto-prueba-producer
   dotnet run --project ProyectoPruebaProducer/ProyectoPruebaProducer.csproj
   ```

4. **Verificar mensajes:**
   - El Producer enviará mensajes cada 10 segundos
   - El Consumer los procesará automáticamente

5. **Detener Kafka (cuando termines):**
   ```bash
   ./detener-kafka.sh
   ```

## 🔧 Crear Topic Manualmente (Opcional)

Si quieres crear el topic `demo-topic` manualmente:

```bash
# Con Docker
docker exec -it kafka kafka-topics.sh \
  --create \
  --topic demo-topic \
  --bootstrap-server localhost:9092 \
  --partitions 1 \
  --replication-factor 1

# Con Kafka local
bin/kafka-topics.sh \
  --create \
  --topic demo-topic \
  --bootstrap-server localhost:9092 \
  --partitions 1 \
  --replication-factor 1
```

**Nota**: Con `KAFKA_AUTO_CREATE_TOPICS_ENABLE=true` (configurado en docker-compose), el topic se crea automáticamente cuando se envía el primer mensaje.

## 🐛 Troubleshooting

### Error: "Cannot connect to Docker daemon"
```bash
# Inicia el servicio Docker
sudo systemctl start docker

# O agrega tu usuario al grupo docker
sudo usermod -aG docker $USER
# Luego cierra sesión y vuelve a iniciar sesión
```

### Error: "Port 9092 already in use"
```bash
# Ver qué está usando el puerto
sudo lsof -i :9092

# O detener contenedores existentes
docker stop $(docker ps -q)
```

### Kafka no responde
```bash
# Ver logs de Kafka
docker-compose logs kafka

# Reiniciar Kafka
docker-compose restart kafka
```

## 📝 Notas

- **Docker Compose** es la opción más fácil y recomendada
- Kafka se ejecuta en `localhost:9092` por defecto
- El topic `demo-topic` se crea automáticamente cuando se envía el primer mensaje
- Para desarrollo, un solo broker es suficiente (replication-factor: 1)

