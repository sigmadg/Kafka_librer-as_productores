import json
from flask import request, abort

from ..utils import nuevoSchemasData, transaction_description
from .example_to_schema import AsyncConverter
from ..constants import async_api_title_template
from ..dto import AsyncApiRequest, AsyncApiType, AmbienteRequest
from ..dto.async_api import TopicoRequest, CertificatesFormatEnum, SchemaFormat

from ..startup import get_singleton, asyncapi_template

from io import BytesIO
import yaml
import gettext
import os

def build_environment_render_data(asyncApiData: AsyncApiRequest, labels):
    environments_data = []

    for env in asyncApiData.ambientes:
        env: AmbienteRequest
        environment = {}
        # Traducciones
        environment["name"] = env.nombre
        environment["host"] = env.host
        environment["description"] = env.descripcion
        environment["securitySchema"] = env.esquemaSeguridad.value
        environment["brokers"] = list(range(1, env.numeroBrokers + 1))
        #environment["isGlue"] = env.get("schemaRegistry") == "aws glue"
        #environment["isConfluent"] = env.get("schemaRegistry") == "confluent schema registry"
        environment["isJks"] = env.certificatesFormat == CertificatesFormatEnum.JKS
        environment["isPem"] = env.certificatesFormat == CertificatesFormatEnum.PEM
        environment["securitySchema"] = env.esquemaSeguridad.value
        environment["translated_truststore_desc"] = labels("servers.bindings.kafka.x-certificates-jks.truststore.description")
        environment["translated_keystore_desc"] = labels("servers.bindings.kafka.x-certificates-jks.keystore.description")
        environment["translated_ca_desc"] = labels("servers.bindings.kafka.x-certificates-pem.ca.description")
        environment["translated_clientCert_desc"] = labels("servers.bindings.kafka.x-certificates-pem.clientCert.description")
        environment["translated_clientKey_desc"] = labels("servers.bindings.kafka.x-certificates-pem.clientKey.description")
        environment["partitions"] = env.particiones
        environment["replicas"] = env.replicas
        environments_data.append(environment)

    topics_data = []
    for topic in asyncApiData.topicos:
        topic: TopicoRequest
        topic_data = {}

        topic_data["topic_schema_name"] = f"{topic.nombre}-{topic.accion.value}-schema".replace(" ", "-").lower()
        topic_data["name"] = topic.nombre
        topic_data["translated_x_access_id"] = labels("components.headers.x-access-id.description")
        topic_data["compressionType"] = topic.compression.value
        topic_data["perTopic"] = topic.particionTopico
        topic_data["partitions"] = topic.numeroParticiones
        topic_data["replicas"] = topic.numeroReplicas

        topic_data["actions"] = []
        topic_data["operations"] = []
        if asyncApiData.tipoAsyncApi == AsyncApiType.PRODUCER:
            topic_data["operations"].append("publish")
            topic_data["actions"].append({"method": "send","label": "publish", "isConsumer": False, "isProducer":True})
            topic_data["topic_full_name"] = (f"TP-{asyncApiData.unidad}-{asyncApiData.dominio}-V{topic.version}-{topic.nombre}-{topic.accion.value}"
                                             .replace(" ", "-").upper())
        else:
            topic_data["operations"].append("subscribe")
            topic_data["actions"].append({"method": "receive","label": "subscribe", "isConsumer": True,"isProducer":False})
            topic_data["topic_full_name"] = (f"TP-{topic.unit}-{topic.domain}-V{topic.version}-{topic.nombre}-{topic.accion.value}"
                                            .replace(" ", "-").upper())

        topics_data.append(topic_data)



    return environments_data, topics_data


def render_async_api(payload: AsyncApiRequest, labels):
    renderer = get_singleton("renderer")

    values = {}
    values["isProducer"] = True if payload.tipoAsyncApi == AsyncApiType.PRODUCER else False
    values["title"] = async_api_title_template(payload)
    values["version"] = payload.version
    values["description"] = payload.descripcion
    values["contentType"] = "application/avro" if payload.tipoEsquema == SchemaFormat.AVRO else "application/json"
    values["client_id"] = payload.idCliente


    if payload.tipoEsquema == SchemaFormat.AVRO:
        values["isAvro"] = True
    else:
        values["isRegistry"] = False
    # 💡 Antes de renderizar, procesa los datos del entorno
    environments, topics = build_environment_render_data(payload, labels)

    values["translated_ssl_auth_description"] = labels("components.securitySchemes.certs.description")
    values["translated_plaintext_auth_description"] = labels("components.securitySchemes.plaintext.description")
    values["environments"] = environments
    values["topics"] = topics
    # values["securitySchemes"] = security_schemes

    return renderer[payload.tipoAsyncApi].render(asyncapi_template, values, escape=lambda u: u), values




class AsyncApiService:

    @staticmethod
    def generar(payload: AsyncApiRequest):
        locales_dir = os.path.join(os.path.dirname(__file__), "locales")
        language = request.headers.get("x-idioma", "en")

        # Establecer el objeto de traducción
        gettext.bindtextdomain("messages", locales_dir)
        gettext.textdomain("messages")
        labels = gettext.translation(
            "messages", locales_dir, languages=[language], fallback=True
        ).gettext

        # Generar el contrato usando Mustache
        asyncapi_contract, values = render_async_api(payload, labels)
        asyncapi_yml = yaml.safe_load(asyncapi_contract)
        transaccionVariable = labels("transaction")
        operacionVariable = labels("operation")

        for topic_payload, topic_render in zip(payload.topicos, values["topics"]):
            topic_payload: TopicoRequest
            schema_name = f"{topic_render['topic_schema_name']}"
            new_schema = nuevoSchemasData(transaccionVariable, operacionVariable)
            # Convertir el string JSON a un diccionario
            operacion_variable = json.loads(topic_payload.payloadOperacion)

            properties = topic_payload.propiedades
            converter = AsyncConverter(properties, language)
            schema = converter.example_to_schema(operacion_variable)
            # Crear el custom_payload con el diccionario convertido
            custom_payload = {
                 transaccionVariable : {},
                 operacionVariable : schema
            }
            new_schema["properties"] = custom_payload
            if payload.tipoAsyncApi == AsyncApiType.PRODUCER:
                new_schema["required"] = [transaccionVariable, operacionVariable]
                transaction_description(payload.unidad, payload.dominio, topic_payload.version, topic_payload.nombre,
                                    topic_payload.accion.value,
                                    new_schema["properties"][transaccionVariable], labels,
                                    payload.tipoAsyncApi == AsyncApiType.PRODUCER
                                    )
            else:
                new_schema["required"] = [transaccionVariable, operacionVariable]
                transaction_description(topic_payload.unit, topic_payload.domain, topic_payload.version, topic_payload.nombre,
                                          topic_payload.accion.value,
                                          new_schema["properties"][transaccionVariable], labels,
                                          payload.tipoAsyncApi == AsyncApiType.PRODUCER
                                        )
            asyncapi_yml["components"]["schemas"][schema_name] = new_schema
            # Generar el YAML como una cadena
            yaml_string = yaml.dump(asyncapi_yml, allow_unicode=True, sort_keys=False)
            # Escribir la cadena YAML en un BytesIO stream
            file_stream = BytesIO()
            file_stream.write(yaml_string.encode("utf-8"))
            file_stream.seek(0)
        return file_stream
