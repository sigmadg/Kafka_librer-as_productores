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
        self.properties = {}
        for item in properties_properties_dict:
            # Asegurar que item es un diccionario y tiene "nombre"
            if isinstance(item, dict) and "nombre" in item:
                nombre = item["nombre"]
                # Crear un diccionario con todas las claves excepto "nombre"
                self.properties[nombre] = {key: value for key, value in item.items() if key != "nombre"}
            else:
                # Si item no es un diccionario válido, saltarlo o usar un valor por defecto
                print(f"Warning: Propiedad inválida ignorada: {item}")

    def _get_description(self, leaf):
        path = ".".join(leaf)
        field_name = path.split('.')[-1] if path else path
        
        # Intentar encontrar la propiedad exacta
        if path in self.properties:
            leaf_config = self.properties[path]
            # Verificar que leaf_config es un diccionario
            if isinstance(leaf_config, dict):
                # Usar la descripción de la propiedad si existe, sino usar solo el nombre del campo
                description = leaf_config.get("descripcion") or field_name
                if leaf_config.get("encriptado", False):
                    description += f" {ENCRYPT_MESSAGE[leaf_config['tipoEncriptado'].value][self.language]}"
                return description
        # Si no se encuentra, buscar la propiedad padre (ej: "operacion" si buscamos "operacion.idVenta")
        # O usar una descripción por defecto
        parts = path.split(".")
        for i in range(len(parts) - 1, 0, -1):
            parent_path = ".".join(parts[:i])
            if parent_path in self.properties:
                parent_config = self.properties[parent_path]
                # Verificar que parent_config es un diccionario antes de usar .get()
                if isinstance(parent_config, dict):
                    # Usar la descripción del padre si existe, sino usar solo el nombre del campo
                    return parent_config.get("descripcion") or field_name
        # Si no se encuentra nada, usar solo el nombre del campo sin prefijo hardcodeado
        return field_name

    def _list_required_children(self, parent: list, children: list):
        required = []
        parent_path = ".".join(parent)
        for child in children:
            child_path = f"{parent_path}.{child}" if parent_path != "" else child
            # Intentar encontrar la propiedad exacta
            if child_path in self.properties:
                child_config = self.properties[child_path]
                # Verificar que child_config es un diccionario
                if isinstance(child_config, dict) and child_config.get("requerido", False):
                    required.append(child)
            # Si no se encuentra, verificar si el padre está marcado como requerido
            elif parent_path in self.properties:
                parent_config = self.properties[parent_path]
                # Verificar que parent_config es un diccionario
                if isinstance(parent_config, dict) and parent_config.get("requerido", False):
                    # Si el padre es requerido, todos los hijos también lo son por defecto
                    required.append(child)
            # Si no hay información, asumir que no es requerido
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
