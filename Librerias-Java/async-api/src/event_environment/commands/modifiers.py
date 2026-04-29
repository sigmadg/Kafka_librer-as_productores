def remove_root_modifiers(example):
    original_keys = [x for x in example.keys()]
    for key in original_keys:
        new_key = key.replace("OPTIONAL", '')
        new_key = new_key.replace("ENCRYPTED", '')
        example[new_key] = example[key]
        if new_key != key:
            del example[key]

def get_example_from_schema(schema, field_name=None, payload=None):
    if payload is None:
        payload = {}
    schema_type = schema["type"]

    if schema_type == "object":
        aux_example = {}
        for field in schema["properties"]:
            get_example_from_schema(schema["properties"][field], field, aux_example)

        if field_name is None:
            for key in aux_example.keys():
                payload[key] = aux_example[key]
            return False
        payload[field_name] = aux_example

    elif schema_type == "array":

        array_example = {}
        array_type = schema["items"]

        get_example_from_schema(array_type, field_name=field_name, payload=array_example)

        array_example = [array_example[field_name]]

        payload[field_name] = array_example

    else:
        payload[field_name] = schema["example"]

def add_modifiers(schema, field_name=None, example=None, required_fields=None):
    if example is None:
        example = {}
    if required_fields is None:
        required_fields = []
    encrypted = False
    schema_type = schema["type"]

    if schema_type == "object":
        aux_example = {}
        parent_encrypted = False
        for field in schema["properties"]:
            aux_obj_encrypted = add_modifiers(schema["properties"][field], field, aux_example,
                                              schema.get("required", []))
            parent_encrypted = True if aux_obj_encrypted else parent_encrypted

        if field_name is None:
            for key in aux_example.keys():
                example[key] = aux_example[key]
            return False

        new_field_name = field_name
        if new_field_name not in required_fields:
            new_field_name = new_field_name + "OPTIONAL"
        if parent_encrypted:
            new_field_name = new_field_name + "ENCRYPTED"
        example[new_field_name] = aux_example
        return parent_encrypted

    elif schema_type == "array":

        array_example = {}
        array_type = schema["items"]

        aux_array_encrypted = add_modifiers(array_type, field_name=field_name, example=array_example,
                                            required_fields=required_fields)
        new_field_name = field_name

        if new_field_name not in required_fields:
            new_field_name = new_field_name + "OPTIONAL"

        if aux_array_encrypted:
            new_field_name = new_field_name + "ENCRYPTED"

        array_example = [array_example[new_field_name]]

        example[new_field_name] = array_example

        return aux_array_encrypted

    else:
        new_key = field_name
        if new_key not in required_fields:
            new_key = new_key + "OPTIONAL"
        if "cifrado" in schema.get("description","") or "encrypted" in schema.get("description",""):
            new_key = new_key + "ENCRYPTED"
            encrypted = True
        example[new_key] = schema["example"]
        return encrypted

def modify_schema(schema):
    result = {}
    add_modifiers(schema, field_name=None, example=result)
    remove_root_modifiers(result)
    return result

def get_examples(schema):
    result = {}
    get_example_from_schema(schema, field_name=None, payload=result)
    return result

def get_schemas(async_api_yml):
    components = async_api_yml.get('components', {})
    return components.get('schemas', {})


# Función para extraer ejemplos de componentes
def extract_modified_payloads(schemas):
    modified_schemas = {}
    for schema_name in schemas.keys():
        modified_schemas[schema_name] = modify_schema(schemas[schema_name])
    return modified_schemas

def extract_payloads(schemas):
    examples = {}
    for schema_name in schemas.keys():
        examples[schema_name] = get_examples(schemas[schema_name])
    return examples
