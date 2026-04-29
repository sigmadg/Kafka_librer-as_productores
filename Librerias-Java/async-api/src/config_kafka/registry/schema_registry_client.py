from ...constants import SCHEMA_REGISTRY
from .base_client import BaseClient
import logging
import requests
import json
import urllib3

# Deshabilitar warnings de SSL para conexiones HTTPS sin verificar certificados
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

from .tools import topic_2_namespace

logger = logging.getLogger(__name__)


class SchemaRegistryClient(BaseClient):

    def __init__(self, schema_registry_base_url, basic_auth):
        super(SchemaRegistryClient, self).__init__()
        self.schema_registry_base_url=schema_registry_base_url
        self.basic_auth = basic_auth

    def get_last_version(self, subject):
        # Verificar si la URL es HTTPS para deshabilitar verificación de certificados
        verify_ssl = not self.schema_registry_base_url.startswith('https://')
        
        response = requests.get(
            f"{self.schema_registry_base_url}/subjects/{subject}/versions", 
            headers={
                'Authorization': f"Basic {self.basic_auth}"
            },
            verify=verify_ssl,
            timeout=10
        )

        if response.status_code != 200:
            logger.error(response.text)
            return None

        result = json.loads(response.text)

        if len(result) > 0:
            return result[-1]
        return None

    def get_schema(self, subject):
        version = self.get_last_version(subject)
        if version is None:
            return None
        
        # Verificar si la URL es HTTPS para deshabilitar verificación de certificados
        verify_ssl = not self.schema_registry_base_url.startswith('https://')
        
        response = requests.get(
            f"{self.schema_registry_base_url}/subjects/{subject}/versions/{ version }/schema",
            headers={
                'Authorization': f"Basic {self.basic_auth}"
            },
            verify=verify_ssl,
            timeout=10
        )
        if response.status_code != 200:
            logger.error(response.text)
            return None
        return response.text

    def handle_schema(self, subject, handler, **kwargs):
        schema = self.get_schema(subject)

        if schema is None:
            error_msg = f"Couldn't find schema {subject}"
            # Si está en modo offline, no lanzar excepción, solo loguear
            if kwargs.get("offline", False):
                logger.warning(f"⚠️  {error_msg} (modo offline activado)")
                return
            # Si no está en modo offline, lanzar excepción
            raise Exception(error_msg)

        kwargs['schema_name'] = subject
        handler(schema, **kwargs)

    def handle_topic_schemas(self, topics: list, handler, **kwargs):
        process_topics = []
        for topic in topics:
            print(f"Processing topic {topic}")
            subject, event_class, event_class_canonical, operation = topic_2_namespace(topic, SCHEMA_REGISTRY, **kwargs)

            if not kwargs.get("offline", False):
                self.handle_schema(subject, handler)
                self.handle_schema(operation, handler)

            process_topics.append({
                'subject': subject,
                "topic": topic,
                "operation": operation,
                "event_class_canonical": event_class_canonical,
                "event_class": event_class
            })
        return process_topics
