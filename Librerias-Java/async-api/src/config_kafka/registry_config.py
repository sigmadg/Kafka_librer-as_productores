
from library_config_vault import Application, Environment
from .registry.glue_client import GlueClient
from .registry import SchemaRegistryClient


def registry_config(app: Application):
    environment: Environment = app.get_environment()
    implementation = environment.get_property("registry.implementation")
    registry_client = None
    if implementation == 'glue':
        registry_name = environment.get_property("registry.glue-registry")
        registry_client = GlueClient(registry_name)
    elif implementation == 'schema-registry':
        url = environment.get_property("registry.url")
        basic_auth = environment.get_property("registry.basicAuth")
        registry_client =  SchemaRegistryClient(url, basic_auth)
    else:
        raise Exception(f'invalid option {implementation}')
    app.get_container().add_bean('base_client', registry_client)


