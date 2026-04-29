import logging
import os
import pystache
from botocore.exceptions import NoCredentialsError

from .dto import AsyncApiType


from .bucket.s3_client import S3Client
from .utils import AppLogger

APP_LOGGER = AppLogger(logging.INFO)

from library_config_vault import Application
from .services.producer import RegistryService, GlueClient
import json
import hashlib
from flask import request

app: Application = Application()
environment = app.get_environment()

bucket_host = environment.get_property("bucket.host")
bucket_name = environment.get_property("bucket.name")
bucket_user = environment.get_property("bucket.credentials.user")
bucket_pass = environment.get_property("bucket.credentials.pass")


# Inicializar GlueClient de forma lazy (no crea el cliente boto3 hasta que se necesite)
# Esto evita que se quede colgado intentando conectarse a AWS al iniciar
try:
    glue_client = GlueClient(registry_name=environment.get_property("glue.registry-name"))
    print("✅ GlueClient inicializado (lazy initialization)")
except Exception as e:
    glue_client = None
    print(f"⚠️  No se pudo inicializar GlueClient: {str(e)}")
    print("   El cliente se creará cuando se necesite (si hay credenciales AWS)")

# Inicializar S3Client
try:
    s3_client = S3Client(bucket_name, 180, "async_api", **{
        "endpoint_url": bucket_host,
        "aws_access_key_id": bucket_user,
        "aws_secret_access_key": bucket_pass
    })
    print("✅ S3Client inicializado")
except Exception as e:
    s3_client = None
    print(f"⚠️  No se pudo inicializar S3Client: {str(e)}")
registry_service = RegistryService(glue_client)
#CACHE_SCHEMA = Cache(duration=timedelta(minutes=30))
#CACHE_CLIENT = Cache(duration=timedelta(minutes=30))
#PRIVATE_KEY = environment.get_property("producer.ssl.key")
#CLIENT_CERT = environment.get_property("producer.ssl.cert")
#CA_CERT = environment.get_property("producer.ssl.ca")

TRANSACTION_SCHEMA = {
}
transaction_avro_es_path = environment.get_property("files.schemaTransaccionAvro")
transaction_avro_en_path = environment.get_property("files.schemaTransactionAvro")
with open(transaction_avro_es_path, "r") as file:
    TRANSACTION_SCHEMA["es"] = file.read()
with open(transaction_avro_en_path, "r") as file:
    TRANSACTION_SCHEMA["en"] = file.read()


# Cargar plantilla principal
asyncapi_template = None
with open(
        os.path.dirname(__file__) + "/templates/async-api/asyncapi_template.mustache", "r"
) as f:
    asyncapi_template = f.read()


def create_renderer():
    """Carga todas las plantillas Mustache y crea un renderizador para Producer y Consumer"""

    with open(
            os.path.dirname(__file__) + "/templates/async-api/servers_template.mustache", "r"
    ,encoding="utf-8") as f:
        servers_template = f.read()

    with open(
            os.path.dirname(__file__) + "/templates/async-api/channels_template.mustache", "r"
    ,encoding="utf-8") as f:
        channels_template = f.read()

    with open(
            os.path.dirname(__file__) + "/templates/async-api/channels_consumer_template.mustache", "r"
   ,encoding="utf-8" ) as f:
        channels_consumer_template = f.read()

    with open(
            os.path.dirname(__file__) + "/templates/async-api/operations_template.mustache", "r"
   ,encoding="utf-8" ) as f:
        operations_template = f.read()

    with open(
            os.path.dirname(__file__) + "/templates/async-api/operations_template_consumer.mustache", "r"
    ,encoding="utf-8") as f:
        operations_consumer_template = f.read()

    with open(
            os.path.dirname(__file__) + "/templates/async-api/components_template.mustache", "r"
   ,encoding="utf-8") as f:
        components_template = f.read()

    # Crear un objeto Renderer y registrar las subplantillas
    return {
        AsyncApiType.PRODUCER: pystache.Renderer(
            string_encoding="utf-8",
            partials={
                "servers_template": servers_template,
                "channels_template": channels_template,
                "operations_template": operations_template,
                "components_template": components_template,
            }
        ),
        AsyncApiType.CONSUMER: pystache.Renderer(
            string_encoding="utf-8",
            partials={
                "servers_template": servers_template,
                "channels_template": channels_consumer_template,
                "operations_template": operations_consumer_template,
                "components_template": components_template,
            }
        )
    }


renderer = create_renderer()

def get_singleton(key):
    singletons = {
        "registry-service": registry_service,
        "glue-client": glue_client,
        "s3_client": s3_client,
        "renderer": renderer
    }
    singleton = singletons.get(key, None)
    if singleton is None:
        raise Exception(f"singleton not found {key}")
    return singleton

# def normalize_json(data):
#     # Convert to a Python object to standardize formatting
#     parsed = json.loads(data)
#     # Sort keys alphabetically and remove whitespace
#     return json.dumps(
#         parsed,
#         sort_keys=True,    # Sort keys to ensure consistent order
#         separators=(',', ':'),  # Remove extra whitespace
#         ensure_ascii=False,     # Handle Unicode properly
#     )
#
# def generate_hash(data):
#     # Normalize the JSON first
#     normalized_data = normalize_json(data)
#     # Create a SHA-256 hash object
#     hasher = hashlib.sha256()
#     # Encode the normalized string to bytes and hash
#     hasher.update(normalized_data.encode('utf-8'))
#     # Return the hexadecimal digest
#     return hasher.hexdigest()
#
# mock_cache = {
#
# }
#
