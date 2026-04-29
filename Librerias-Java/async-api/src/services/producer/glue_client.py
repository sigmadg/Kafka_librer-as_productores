import logging
import re
import boto3

logger = logging.getLogger(__name__)

pattern = re.compile("^TP-([a-zA-Z\-]+)-(V[\d])+-([a-zA-Z\-]+)$")

class GlueClient:

    registry_name: str = None

    def __init__(self, **config):
        self.client = boto3.client('glue', region_name="us-east-1")
        self.registry_name = config.get("registry_name", "default_registry")

    def get_last_version(self, subject):
        response = self.client.get_schema(
            RegistryId={
                'RegistryName': self.registry_name,
                'SchemaName': subject
            }
        )

        return response['LatestSchemaVersion']

    def get_schema(self, subject):
        response = self.client.get_schema_version(
            SchemaId={
                'RegistryName': self.registry_name,
                'SchemaName': subject
            },
            SchemaVersionNumber={
                'LatestVersion': True
            }
        )
        return response["SchemaDefinition"]

