from confluent_kafka.admin import AdminClient

from library_config_vault import Environment

from ...app import scope_per_request
from ...dto.async_api import BuildAdapterRequest


@scope_per_request("admin_client", AdminClient)
def get_bean_admin_client(environment: Environment = None, payload = None):
    if environment is None or payload is None:
        raise Exception("Not in the rigth context")
    language = payload.headers.get("x-idioma", "en")
    build_adapter_req = BuildAdapterRequest(**payload)
    kafka_config: dict = environment.get_property('kafka-config')
    kafka_config["bootstrap.servers"] = build_adapter_req.bootstrap_server

    return AdminClient(kafka_config)



