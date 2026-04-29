import logging
import re
import boto3
import json
from .base_client import BaseClient

GLUE = 'glue'

from .tools import topic_2_namespace

logger = logging.getLogger(__name__)

pattern = re.compile("^TP-([a-zA-Z\-]+)-(V[\d])+-([a-zA-Z\-]+)$")

class GlueClient(BaseClient):

    def __init__(self, registry_name):
        super(GlueClient, self).__init__()
        self.client = boto3.client('glue')
        self.registry_name = registry_name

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

    def handle_schema(self, subject, handler, **kwargs):
        schema = self.get_schema(subject)


        if schema is None:
            raise Exception(f"Couldn't find schema {subject}")

        schema_obj = json.loads(schema)


        for field in schema_obj["fields"]:
            type_ref = f'{field.get("type").get("namespace")}.{field.get("type").get("name")}'
            field["type"] = type_ref

        schema_join = json.dumps(schema_obj)

        kwargs['schema_name'] = kwargs.get("topic")
        handler(schema_join, **kwargs)

        object_subject = {}
        object_aux = json.loads(schema)

        for field in object_aux["fields"]:
            if field.get("name") == "operacion" or field.get("name") == "operation":
                schema = json.dumps(field["type"])
                object_subject = field["type"]
        kwargs['schema_name'] = f"{object_subject['namespace']}.{object_subject['name']}"
        handler(schema, **kwargs)


    def handle_topic_schemas(self, topics: list, handler, **kwargs):
        process_topics = []
        for topic in topics:
            print(f"Processing topic {topic}")
            subject, event_class, event_class_canonical, operation = topic_2_namespace(topic, GLUE, **kwargs)



            if not kwargs.get("offline", False):
                self.handle_schema(subject, handler, joined_subject=True, topic=topic, **kwargs)

            process_topics.append({
                'subject': subject,
                "topic": topic,
                "operation": operation,
                "event_class_canonical": event_class_canonical,
                "event_class": event_class
            })
        return process_topics
