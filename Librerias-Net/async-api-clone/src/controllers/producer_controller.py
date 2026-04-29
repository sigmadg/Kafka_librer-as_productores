from avro.errors import AvroTypeException
from flask import Blueprint, make_response, request
from datetime import datetime

from ..config_kafka.registry.base_client import BaseClient
from ..dto.async_api import SchemaFormat
from ..dto.send_event import Transaction
from ..dto import SendEventRequest
from ..services.producer import ProducerWrapper
from ..startup import environment, app, TRANSACTION_SCHEMA
from ..utils import constants, generar_folio
import json
from fastavro import parse_schema
producer_blueprint = Blueprint("producer_blueprint", __name__)


class ProducerController:

    @staticmethod
    def get_producer(topic_name, request_config, avro, registry_name) -> ProducerWrapper:
        schema = None
        if avro:
            registry_service: BaseClient = app.container.base_client()
            schemas = []
            lang = request.headers.get("x-language")
            schema_properties = registry_service.handle_topic_schemas([topic_name], lambda x, **k: schemas.append(x), **{"lang": lang})
            if len(schema_properties) != 1:
                raise Exception("No schema found")

            named_schemas = {}
            parse_schema(json.loads(TRANSACTION_SCHEMA[lang]), named_schemas=named_schemas)
            parse_schema(json.loads(schemas[1]), named_schemas=named_schemas)
            schema = parse_schema(json.loads(schemas[0]), named_schemas=named_schemas)


        kafka_config = environment.get_property("kafka")
        ProducerController._merge_keys(request_config, kafka_config)

        return ProducerWrapper(schema, avro, request_config, topic=topic_name)

    @staticmethod
    def _merge_keys(left: dict, right: dict):
        if not isinstance(right, dict) or not isinstance(left, dict):
            return
        for key in right.keys():
            if key not in left.keys():
                left[key] = right[key]
            else:
                merge_value = left.get(key, None)
                if merge_value is None:
                    left[key] = right[key]
                    continue
                ProducerController._merge_keys(left[key], right[key])

    @staticmethod
    @producer_blueprint.route('/send-mock', methods=['POST'])
    def produce_mock():

        try:
            english = request.headers.get("x-language") != "en"
            transaction_id=generar_folio()[:-4] + "-MOCK"

            topic = request.json.get("topic")

            now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

            transaction = Transaction(id=transaction_id,
                                      dateTime=now,
                                      name=topic.get("name"),
                                      action=topic.get("action"),
                                      processStartDate=now,
                                      processEndDate=now
                                      )

            event = {
                "transaction": json.loads(transaction.model_dump_json(by_alias=english)),
                **request.json.get("event")
            }

            environment = request.json.get("environment")


            host = environment.get("host", None)
            port = environment.get("port", None)
            registry_name = environment.get("registryName", None)

            if host is None or port is None:
                raise Exception("host and port are required")

            request_config = {
                "bootstrap.servers": f"{host}:{port}",
                #"security.protocol": "SSL",
                #"ssl.certificate.pem": CLIENT_CERT,
                #"ssl.key.pem": PRIVATE_KEY,
                #"ssl.ca.pem": CA_CERT
            }

            client_cert =  environment.get("cert", None)
            client_key = environment.get("key", None)
            ca =  environment.get("ca", None)

            avro = True if request.json.get("format", SchemaFormat.JSON.value) == SchemaFormat.AVRO.value else False

            if client_cert is not None and ca is not None and client_key is not None:
                request_config["security.protocol"] = "SSL"
                request_config["ssl.certificate.pem"] = client_cert.replace("\\n","\n")
                request_config["ssl.key.pem"] = client_key.replace("\\n","\n")
                request_config["ssl.ca.pem"] = ca.replace("\\n","\n")

            payload: SendEventRequest = SendEventRequest(**event)

            topic_name: str = f"TP-{payload.transaction.name}-{payload.transaction.action}"
            print(f"THIS IS TOPIC NAME {topic_name}")
            producer_wrapper: ProducerWrapper = ProducerController.get_producer(
                topic_name, request_config, avro, registry_name
            )
            try:
                result = producer_wrapper.send("", payload.model_dump_json(by_alias=english))
                result["transactionId"] = transaction_id
                result["message"] = constants.HEALTH

                if result.get("error", None) is not None:
                    return make_response({
                        "error": result["error"].str(),
                    }), 500

                return make_response(result), 200
            except Exception as e:
                return make_response({
                        "error": "invalid event payload",
                    }), 500
        except AvroTypeException as e:
            return make_response({
                        "error": str(e),
                    }), 500
        except Exception as e:
            return make_response({
                        "error": str(e),
                    }), 500
