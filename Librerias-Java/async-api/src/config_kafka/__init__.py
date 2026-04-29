from library_config_vault import Application, depends_on, bean_name, profile
from .kafka_admin import kafka_admin_config
from .registry_config import registry_config
import boto3

@profile("aws")
@bean_name('secret_manager_client')
def secret_manager_client_config(app: Application):
    secret_manager_client = boto3.client('secretsmanager')
    app.get_container().add_bean('secret_manager_client', secret_manager_client)


@profile("aws")
@depends_on(['secret_manager_client'])
@bean_name('secret_manager_config_reader')
def secrets_util_config(app: Application):
    secrets_util = SecretsUtil(app)
    app.get_container().add_bean('secrets_util', secrets_util)
    #configs = secrets_util.download_pem_from_secrets(app.get_environment().get_property("secret_name"))
    configs = {
        'security.protocol': 'SSL',
        'ssl.ca.location': "",   # Ruta al archivo CA
        'ssl.certificate.location': "",  # Ruta al archivo de certificado
        'ssl.key.location': "",  # Ruta al archivo de clave privada
        'ssl.key.password': ""  # Contraseña de la clave privada
    }
    app.get_environment().add_source({
        "kafka-config": configs
    })



