from confluent_kafka.admin import AdminClient
import logging
import os

from library_config_vault import Application, Environment

# Suprimir logs de librdkafka (los mensajes %6|...|FAIL|rdkafka#producer-1|)
# Estos mensajes aparecen cuando Kafka no está disponible, pero no son críticos
os.environ.setdefault('RDKAFKA_LOG_LEVEL', '0')  # 0 = no logs, 7 = debug

# Configurar logger de confluent_kafka para suprimir warnings de conexión
kafka_logger = logging.getLogger('confluent_kafka')
kafka_logger.setLevel(logging.ERROR)  # Solo mostrar errores, no warnings

# Suprimir logs de librdkafka específicamente
rdkafka_logger = logging.getLogger('confluent_kafka.cimpl')
rdkafka_logger.setLevel(logging.ERROR)


def kafka_admin_config(app: Application):
    environment: Environment = app.get_environment()

    kafka_config = environment.get_property('kafka-config')
    print(f"Configurando kafka {kafka_config}")
    
    # Agregar configuración para reducir intentos de conexión y suprimir logs
    if isinstance(kafka_config, dict):
        kafka_config = kafka_config.copy()
        # Reducir timeouts para que falle rápido si Kafka no está disponible
        kafka_config.setdefault('socket.timeout.ms', 1000)
        kafka_config.setdefault('metadata.request.timeout.ms', 1000)
        kafka_config.setdefault('socket.connection.setup.timeout.ms', 1000)
        # Suprimir logs de librdkafka
        kafka_config.setdefault('log_level', '0')  # 0 = no logs
    
    admin_client = AdminClient(kafka_config)
    app.get_container().add_bean('kafka_client', admin_client)
