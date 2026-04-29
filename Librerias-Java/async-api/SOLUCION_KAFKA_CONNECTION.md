# 🔧 Solución: Errores de Conexión a Kafka

## 📋 Problema

Los logs muestran errores repetidos de conexión a Kafka:
```
FAIL|rdkafka#producer-1| [thrd:localhost:9092/bootstrap]: localhost:9092/bootstrap: 
Connect to ipv4#127.0.0.1:9092 failed: Connection refused
```

## ✅ Solución Aplicada

Se ha modificado `src/services/producer/generic_producer.py` para:
1. **Suprimir logs de errores de conexión**: Los errores de `confluent_kafka` ahora se muestran solo a nivel ERROR
2. **Configurar timeouts más cortos**: Para que los intentos de conexión fallen más rápido
3. **Deshabilitar logs de conexión**: Para reducir el ruido en los logs

## 🔍 ¿Por qué ocurre esto?

El `Producer` de `confluent_kafka` intenta conectarse a Kafka inmediatamente cuando se crea, incluso si no se va a usar. Esto es un comportamiento conocido de la librería.

## 💡 Opciones de Solución

### Opción 1: Ignorar los errores (Recomendado si no usas Kafka)
Si solo estás usando los endpoints `/async-apis` y `/generate-adapter`, estos errores no afectan la funcionalidad. Los cambios aplicados reducen significativamente el ruido en los logs.

### Opción 2: Iniciar Kafka localmente
Si necesitas usar el endpoint `/send-mock` o probar funcionalidades que requieren Kafka:

```bash
# Con Docker
docker run -d --name kafka \
  -p 9092:9092 \
  apache/kafka:latest

# O con docker-compose
docker-compose up -d kafka
```

### Opción 3: Configurar Kafka en la configuración
Si tienes un servidor Kafka remoto, actualiza `src/resources/config.yml`:

```yaml
kafka-config:
  bootstrap.servers: tu-servidor-kafka:9092
```

## 📝 Notas Importantes

1. **Los endpoints `/async-apis` y `/generate-adapter` NO requieren Kafka** - Funcionan perfectamente sin Kafka corriendo
2. **El endpoint `/send-mock` SÍ requiere Kafka** - Solo este endpoint necesita Kafka activo
3. **Los errores son solo de logging** - No afectan la funcionalidad de los otros endpoints

## ✅ Verificación

Después de los cambios, los logs deberían mostrar menos errores de conexión. Los endpoints principales seguirán funcionando normalmente.

## 🚀 Próximos Pasos

1. Si no necesitas Kafka, simplemente ignora estos mensajes
2. Si necesitas Kafka, inicia un servidor Kafka local o configura uno remoto
3. Los endpoints `/async-apis` y `/generate-adapter` funcionan independientemente de Kafka

