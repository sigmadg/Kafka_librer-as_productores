from .glue_client import GlueClient


class RegistryService:
    glue_client = None

    def __init__(self, glue_client: GlueClient):
        self.glue_client = glue_client

    def get_schema(self, topic):
        schema = self.glue_client.get_schema(topic)
        return schema


