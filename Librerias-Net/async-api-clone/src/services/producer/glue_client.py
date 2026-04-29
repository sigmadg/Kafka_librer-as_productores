import logging
import re
import boto3
from botocore.exceptions import NoCredentialsError, ClientError
from botocore.config import Config

logger = logging.getLogger(__name__)

pattern = re.compile("^TP-([a-zA-Z\-]+)-(V[\d])+-([a-zA-Z\-]+)$")

class GlueClient:

    registry_name: str = None
    _client = None
    _region_name = "us-east-1"

    def __init__(self, **config):
        # No crear el cliente inmediatamente, hacerlo lazy
        self.registry_name = config.get("registry_name", "default_registry")
        self._region_name = config.get("region_name", "us-east-1")
        # Configurar timeout para evitar que se quede colgado
        self._boto_config = Config(
            connect_timeout=5,
            read_timeout=5,
            retries={'max_attempts': 1}
        )
    
    @property
    def client(self):
        """Lazy initialization del cliente de boto3"""
        if self._client is None:
            try:
                # Intentar crear el cliente con timeout corto
                self._client = boto3.client(
                    'glue', 
                    region_name=self._region_name,
                    config=self._boto_config
                )
                logger.info("Glue client initialized successfully")
            except (NoCredentialsError, Exception) as e:
                logger.warning(f"Could not initialize Glue client: {str(e)}")
                # Crear un cliente mock o None para evitar errores
                self._client = None
        return self._client

    def get_last_version(self, subject):
        if self.client is None:
            raise NoCredentialsError("Glue client is not available. Check AWS credentials.")
        
        try:
            response = self.client.get_schema(
                RegistryId={
                    'RegistryName': self.registry_name,
                    'SchemaName': subject
                }
            )
            return response['LatestSchemaVersion']
        except (ClientError, NoCredentialsError) as e:
            logger.error(f"Error getting schema version for {subject}: {str(e)}")
            raise

    def get_schema(self, subject):
        if self.client is None:
            raise NoCredentialsError("Glue client is not available. Check AWS credentials.")
        
        try:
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
        except (ClientError, NoCredentialsError) as e:
            logger.error(f"Error getting schema for {subject}: {str(e)}")
            raise

