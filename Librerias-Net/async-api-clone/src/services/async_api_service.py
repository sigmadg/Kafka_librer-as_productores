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
        try:
            translation = gettext.translation(
                "messages", locales_dir, languages=[language], fallback=True
            )
            labels = translation.gettext
        except Exception as e:
            # Si falla la carga de traducciones, usar gettext sin traducción
            print(f"Warning: No se pudieron cargar las traducciones: {e}")
            labels = gettext.gettext

        # Generar el contrato usando Mustache
        asyncapi_contract, values = render_async_api(payload, labels)
        asyncapi_yml = yaml.safe_load(asyncapi_contract)
        transaccionVariable = labels("transaction") or "transaction"
        operacionVariable = labels("operation") or "operation"

        for topic_payload, topic_render in zip(payload.topicos, values["topics"]):
            topic_payload: TopicoRequest
            schema_name = f"{topic_render['topic_schema_name']}"
            new_schema = nuevoSchemasData(transaccionVariable, operacionVariable)
            # Convertir el string JSON a un diccionario
            try:
                operacion_variable = json.loads(topic_payload.payloadOperacion)
            except json.JSONDecodeError as e:
                raise ValueError(f"Error al parsear payloadOperacion: {str(e)}")

            # Validar que operacion_variable sea un diccionario
            if not isinstance(operacion_variable, dict):
                raise ValueError(f"payloadOperacion debe ser un objeto JSON, pero se recibió: {type(operacion_variable).__name__}")

            # Si el payloadOperacion contiene transaccion y operacion, extraer solo operacion
            # porque transaccion se genera automáticamente con transaction_description
            if transaccionVariable in operacion_variable and operacionVariable in operacion_variable:
                # El payloadOperacion tiene la estructura completa {transaccion: {...}, operacion: {...}}
                # Extraer solo la parte de operacion
                operacion_variable = operacion_variable[operacionVariable]
                # Validar que la operacion extraída sea un diccionario
                if not isinstance(operacion_variable, dict):
                    operacion_variable = {}
            elif transaccionVariable in operacion_variable:
                # Solo tiene transaccion, usar un objeto vacío para operacion
                operacion_variable = {}
            # Si solo tiene operacion o no tiene ninguna de las dos, usar el objeto completo

            properties = topic_payload.propiedades
            # Filtrar propiedades para incluir solo las que están en operacion
            # Las propiedades de transaccion se manejan automáticamente
            operacion_properties = [
                prop for prop in properties 
                if prop.nombre == operacionVariable or prop.nombre.startswith(f"{operacionVariable}.")
            ]
            try:
                converter = AsyncConverter(operacion_properties, language)
                # Asegurar que operacion_variable es un diccionario antes de pasarlo
                if not isinstance(operacion_variable, dict):
                    operacion_variable = {}
                schema = converter.example_to_schema(operacion_variable)
            except AttributeError as e:
                if "'str' object has no attribute 'get'" in str(e):
                    raise ValueError(f"Error al procesar operacion: se esperaba un objeto pero se recibió un string. operacion_variable type: {type(operacion_variable)}, value: {operacion_variable}")
                raise
            # Crear el custom_payload con el diccionario convertido
            custom_payload = {
                 transaccionVariable : {},
                 operacionVariable : schema
            }
            new_schema["properties"] = custom_payload
            if payload.tipoAsyncApi == AsyncApiType.PRODUCER:
                new_schema["required"] = [transaccionVariable, operacionVariable]
                # Verificar que la clave existe antes de acceder
                if transaccionVariable not in new_schema["properties"]:
                    raise KeyError(f"La clave '{transaccionVariable}' no existe en properties. Claves disponibles: {list(new_schema['properties'].keys())}")
                transaction_description(payload.unidad, payload.dominio, topic_payload.version, topic_payload.nombre,
                                    topic_payload.accion.value,
                                    new_schema["properties"][transaccionVariable], labels,
                                    payload.tipoAsyncApi == AsyncApiType.PRODUCER
                                    )
            else:
                new_schema["required"] = [transaccionVariable, operacionVariable]
                # Verificar que la clave existe antes de acceder
                if transaccionVariable not in new_schema["properties"]:
                    raise KeyError(f"La clave '{transaccionVariable}' no existe en properties. Claves disponibles: {list(new_schema['properties'].keys())}")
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
