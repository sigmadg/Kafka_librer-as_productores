from pydantic import BaseModel
from typing import List, Optional
from enum import Enum


class SchemaFormat(Enum):
  JSON = "JSON"
  AVRO = "AVRO"

class AsyncApiType(Enum):
  PRODUCER = "producer"
  CONSUMER = "consumer"

class SecuritySchemaEnum(Enum):
    SSL = "ssl"
    PLAINTEXT = "plaintext"

class CertificatesFormatEnum(Enum):
  PEM = "pem"
  JKS = "jks"

class CompressionType(Enum):
    NONE = "none"
    SNAPPY = "snappy"
    GZIP = "gzip"
    LZ4 = "lz4"

class TopicActionEnum(Enum):
  ADD = "add"
  UPDATE = "update"
  REMOVE = "remove"
  READ = "read"


class EncryptionTypeEnum(Enum):
  AES = "AES/GCM/NoPadding"
  RSA = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"
  FERNETAES = "FERNET-AES/CBC/PKCS5Padding"
  NONE = "NINGUNO"

class PropiedadesRequest(BaseModel):
    nombre: str
    descripcion: str
    requerido: bool
    encriptado: bool
    tipoEncriptado: EncryptionTypeEnum


class TopicoRequest(BaseModel):
  nombre: str
  unit: Optional[str] = None
  domain: Optional[str] = None
  version: Optional[int] = None
  accion: TopicActionEnum
  propiedades: List[PropiedadesRequest]
  particionTopico: bool
  numeroReplicas: int
  numeroParticiones: int
  compression: CompressionType
  payloadOperacion: str


class AmbienteRequest(BaseModel):
    nombre: str
    nombreCorto: str
    descripcion: str
    host: str
    numeroBrokers: int
    replicas: int
    particiones: int
    esquemaSeguridad: SecuritySchemaEnum
    certificatesFormat: Optional[CertificatesFormatEnum]

class AsyncApiRequest(BaseModel):
    unidad: str
    dominio: str
    version: str
    descripcion: str
    numeroParticiones: int
    numeroReplicas: int
    idCliente: str
    ambientes: List[AmbienteRequest]
    topicos: List[TopicoRequest]
    tipoAsyncApi: AsyncApiType
    tipoEsquema: SchemaFormat

class BuildAdapterRequest(BaseModel):
    asyncApiData: AsyncApiRequest
    environment: str
    host: str
    jdk: str
    springVersion: str
    adapterVersion: str
    libraryVersion: str
    domain: str
    unit: str
