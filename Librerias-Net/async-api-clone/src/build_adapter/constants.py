import os

PATH_SEP = os.path.sep


def _replace_path_sep(path):
    return path.replace('/', PATH_SEP)


BASE_PACKAGE_CONSUMER = "com.gs.ftt.consumer"
BASE_PACKAGE_PRODUCER = "com.gs.ftt.producer"
POM_FILE = "pom.xml"

AUTOCONFIG_IMPORTS = {
    "17-2": "spring.factories",
    "17-3": "org.springframework.boot.autoconfigure.AutoConfiguration.imports",
    "21-2": "org.springframework.boot.autoconfigure.AutoConfiguration.imports",
    "21-3": "org.springframework.boot.autoconfigure.AutoConfiguration.imports"
}
TP_LLAVES = "TP-SEGURIDAD-V1-LLAVES-ADD"
JAVA_CODE_PATH = _replace_path_sep("/src/main/java")
AVRO_COMMON_PACKAGE = _replace_path_sep("/src/main/java/com/gs/ftt/streaming")
CLASS_OPERATION_NAME = {
    "es": "Operacion",
    "en": "Operation"
}

DEFAULT_LIBRARY_VERSION = "0.0.6"

SCHEMA_REGISTRY = 'confluent'
