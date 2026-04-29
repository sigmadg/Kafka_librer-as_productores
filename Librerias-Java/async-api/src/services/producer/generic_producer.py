import io
import threading
from confluent_kafka import Producer
import fastavro
import json
import logging
import os

# Configurar logging para suprimir errores de conexión de Kafka
# Solo mostrar errores críticos, no warnings de conexión
kafka_logger = logging.getLogger('confluent_kafka')
kafka_logger.setLevel(logging.CRITICAL)

# También suprimir logs de librdkafka
rdkafka_logger = logging.getLogger('confluent_kafka.cimpl')
rdkafka_logger.setLevel(logging.CRITICAL)

class ProducerWrapper:
    def __init__(self, schema: str, is_avro: bool, kafka_properties: {}, **config: {}):
        print(kafka_properties)
        # Configurar el producer para que no intente conectarse inmediatamente
        kafka_properties = kafka_properties.copy()
        # Agregar configuración para reducir intentos de conexión y logs
        kafka_properties.setdefault('socket.timeout.ms', 1000)
        kafka_properties.setdefault('metadata.request.timeout.ms', 1000)
        kafka_properties.setdefault('socket.connection.setup.timeout.ms', 1000)
        # Deshabilitar logs de conexión
        kafka_properties.setdefault('log.connection.close', False)
        # Reducir verbosidad de logs
        kafka_properties.setdefault('log_level', '0')  # 0 = no logs, 7 = debug
        # Configurar callback de error para suprimir logs
        kafka_properties.setdefault('error_cb', lambda err: None if 'Connection refused' in str(err) else print(f"Kafka error: {err}"))
        self.producer: Producer = Producer(kafka_properties)
        self.avro: bool = is_avro
        self.schema = schema
        self.topic = config.get("topic")

    def default_error_handler(self, key, msg, error):
        print(f"Error al enviar el mensaje {key} {msg} {error}")

    def _get_callback(self):
        def callback(error, message):
            if error is None:
                print(f"Success: {message.partition()} {message.offset()}")
            else:
                print(f"Error: {error}")
        return callback

    def send(self, key, message):
        result_data = {}
        event = threading.Event()
        def callback(error, msg):
            print("running callback")
            if error is None:
                result_data["partition"] = msg.partition()
                result_data["offset"] = msg.offset()
            else:
                result_data["error"] = error
            print("release thread")
            event.set()
        value = message.encode("utf-8")
        if self.avro:
            buffer = io.BytesIO()
            fastavro.schemaless_writer(buffer, self.schema, json.loads(message))
            value = buffer.getvalue()

        self.producer.produce(topic=self.topic, key=key, value=value, on_delivery=callback)
        self.producer.flush()
        event.wait()
        print(f"Esperando respuesta {str(result_data)}")
        return result_data
    def close(self):
        self.producer.flush()
