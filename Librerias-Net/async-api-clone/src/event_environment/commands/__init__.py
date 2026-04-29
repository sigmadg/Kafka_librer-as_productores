import os
import time
import yaml
import json

from ...utils.dict_utils import get_nested_value
from .admin_kafka import create_kafka_topics
from .modifiers import extract_payloads, extract_modified_payloads, get_schemas
from .registry import send_payload
from library_config_vault import Application
import re

#from .kafka_client_wrapper import get_bean_admin_client

SCHEMA_NAME_REGEX = re.compile(r'([\w-]+)-schema')

def _get_property(source, path:str):
        value = source.get(path, None)
        if value is None:
            raise Exception("Property not found")
        return value

def get_property(source, property: str):
    path = property.split(".")
    property_value = source
    for item in path:
       property_value = _get_property(property_value, item)
    return property_value

def topic_name_by_schema_key(schema_name):
    match = SCHEMA_NAME_REGEX.search(schema_name)
    if match is None:
        raise Exception('Invalid schema name')
    return match.group(1)

def generate_event_environment_v2(app: Application, asyncapi_str, output_dir, **kwargs):
    os.makedirs(output_dir, exist_ok=True)
    environment = kwargs.get("environment", None)
    if environment is None:
        kwargs["no_topics"] = True
    print(f'output path {output_dir}')
    # Cargar el archivo YAML
    asyncapi_data = yaml.safe_load(asyncapi_str)

    # Extraer los ejemplos JSON
    schemas = get_schemas(asyncapi_data)
    modified_payloads = extract_modified_payloads(schemas)
    payloads = extract_payloads(schemas)

    for schema_name in payloads.keys():
        topic_name = topic_name_by_schema_key(schema_name)
        output_path = os.path.join(output_dir, f"{topic_name}.curl.txt")
        with open(output_path, 'w') as json_file:

            json_payload = json.dumps(payloads[schema_name], indent=2)

            curl = f"curl --location 'http://localhost:8090/{topic_name}' --header 'Content-Type: application/json' --data '{json_payload}'"
            json_file.write(curl)

            print(f"Saved example payload for {schema_name} to {output_path}")


    with open(os.path.join(output_dir, f"topics.txt"), 'w') as topics_file:
        topics_file.write(" ".join([topic for topic in asyncapi_data.get('channels').keys()]))

    if not kwargs.get("no_topics", True):
        # # Crear los tópicos de Kafka especificados en el AsyncAPI
        # kafka_binding_server = asyncapi_data.get("servers").get(environment).get("bindings").get("kafka")

        default_environment = kwargs.get("environment", "ENTORNO DE DESARROLLO")
        environment = get_nested_value(asyncapi_data, f"servers.{default_environment}")
        default_partitions = get_nested_value(environment, "bindings.kafka.x-partitions")
        default_replicas = get_nested_value(environment, "bindings.kafka.x-replicas")

        create_kafka_topics(
            app.container.kafka_client(), asyncapi_data.get('channels', {}), default_partitions,
            default_replicas)


        # create_kafka_topics(app.container.kafka_client(), asyncapi_data.get('channels', {}), kafka_binding_server)
        #create_kafka_topics(get_bean_admin_client(), asyncapi_data.get('channels', {}), kafka_binding_server)

    # Enviar cada ejemplo JSON al microservicio en localhost (solo si no está en modo offline)
    if not kwargs.get("offline", False):
        for schema_name, example in modified_payloads.items():
            print(f"Sending example for schema: {schema_name}")
            url = app.env.resolve_value('${services.microservice-schema-register.host:http://localhost:8080}${services.microservice-schema-register.resource:/ut/avr/schema/infer/generar}')
            send_payload(example, url)
            time.sleep(3)
    else:
        print("⚠️  Modo offline activado. Saltando envío de payloads al servicio de schema registry.")
