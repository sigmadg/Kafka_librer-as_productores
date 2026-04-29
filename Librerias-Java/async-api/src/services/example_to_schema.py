def is_primitive(example):
    return (isinstance(example, int)
        or isinstance(example, float)
        or isinstance(example, str))


ASYNC_API_TYPE = {
    "str": "string",
    "int": "integer",
    "float": "number",
    "bool": "boolean",
    "list": "array",
    "NoneType": "string"
}

ENCRYPT_MESSAGE = {
    "AES/GCM/NoPadding": {
        "es": "Importante: Campo cifrado con llaves simétricas AES AES/GCM/NoPadding encoding UTF-8 y un código de autenticación obtenidas del tópico de seguridad de llaves rotativas.",
        "en": "Important: Field encrypted with symmetric AES AES/GCM/NoPadding UTF-8 encoding keys and an authentication code obtained from the rotating keys security topic."
    },
    "FERNET-AES/CBC/PKCS5Padding": {
        "es": "Importante: Campo cifrado con llaves simétricas FERNET-AES/CBC/PKCS5Padding encoding UTF-8 obtenidas del tópico de seguridad de llaves rotativas.",
        "en": "Important: Field encrypted with symmetric FERNET-AES/CBC/PKCS5Padding UTF-8 encoding keys obtained from the rotating keys security topic."
    },
    "RSA/ECB/OAEPWithSHA-256AndMGF1Padding": {
        "es": "Importante: Campo cifrado con un par de llaves asimétricas RSA RSA/ECB/OAEPWithSHA-256AndMGF1Padding encoding UTF-8 obtenidas del tópico de seguridad de llaves rotativas.",
        "en": "Important: Field encrypted with asymmetric RSA RSA/ECB/OAEPWithSHA-256AndMGF1Padding UTF-8 encoding key pair obtained from the rotating keys security topic."
    }
}



class AsyncConverter:

    def __init__(self, properties_properties,language):
        properties_properties_dict = [item.dict() for item in properties_properties]
        self.language=language
        self.properties = {
            item["nombre"]: {key: value for key, value in item.items() if key != "nombre"}
            for item in properties_properties_dict
        }

    def _get_description(self, leaf):
        path = ".".join(leaf)
        leaf_config = self.properties[path]
        description = leaf_config["descripcion"]

        if leaf_config["encriptado"]:

            description += f" {ENCRYPT_MESSAGE[leaf_config['tipoEncriptado'].value][self.language]}"
        return description

    def _list_required_children(self, parent: list, children: list):
        required = []
        parent_path = ".".join(parent)
        for child in children:
            if self.properties[f"{parent_path}.{child}" if parent_path != "" else child]["requerido"]:
                required.append(child)
        return required

    def example_to_schema(self, example, schema: dict = None, path: list = None):
        if schema is None:
            schema = {}
        if path is None:
            path = []

        if isinstance(example, dict):
            schema["type"] = "object"
            schema["required"] = self._list_required_children(path, [x for x in example.keys()])
            schema["properties"] = {
                k : {}
                for k, v in example.items()
            }
            properties = schema["properties"]
            for property in properties:
                property_path = [*path, property]
                self.example_to_schema(example[property], properties[property], property_path)

        if isinstance(example, list):
            schema["type"] = "array"
            schema["description"] = self._get_description(path)
            example_item = example[0]
            #if isinstance(example_item, dict):

            array_item_type = {}
            self.example_to_schema(example_item, array_item_type, path)
            schema["items"] = array_item_type

        if is_primitive(example):
            schema["type"] = ASYNC_API_TYPE[type(example).__name__]
            schema["description"] = self._get_description(path)
            schema["example"] = example

        return schema
