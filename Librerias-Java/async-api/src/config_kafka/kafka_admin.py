from confluent_kafka.admin import AdminClient

from library_config_vault import Application, Environment


def kafka_admin_config(app: Application):
    environment: Environment = app.get_environment()

    kafka_config = environment.get_property('kafka-config')
    print(f"Configurando kafka {kafka_config}")
    admin_client = AdminClient(kafka_config)
    app.get_container().add_bean('kafka_client', admin_client)
