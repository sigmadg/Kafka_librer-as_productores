import builtins

from ..utils.templates import topic_name_template


def process_nested_arrays(json_data):
    def add_array_properties(obj):
        if isinstance(obj, dict):
            for key, value in obj.items():
                if isinstance(value, list):
                    obj[key] = {"type": "array", "items": value}
                    for item in value:
                        if isinstance(item, dict):
                            add_array_properties(item)
                elif isinstance(value, dict):
                    add_array_properties(value)

    def convert_array_to_object(obj):
        if isinstance(obj, list):
            if len(obj) == 1 and isinstance(obj[0], dict):
                return obj[0]
            else:
                return {"type": "array", "items": obj}
        return obj

    def process_arrays(obj):
        if isinstance(obj, dict):
            for key, value in obj.items():
                if isinstance(value, (dict, list)):
                    obj[key] = process_arrays(value)
            return obj
        elif isinstance(obj, list):
            obj = [process_arrays(item) for item in obj]
            return convert_array_to_object(obj)
        else:
            return obj

    add_array_properties(json_data)
    return process_arrays(json_data)


def nuevoSchemasData(str_transaction_label, str_operation_label):
    return {
        "type": "object",
        "required": [str_transaction_label, str_operation_label],
        "properties": {},
    }


def agregarLlaveExample(obj):
    if isinstance(obj, dict):
        for key, value in obj.items():
            print("campo " +str(key) + " : " + str(value))
            if (
                key == "type"
                and isinstance(value, (str, int, float))
                and value != "array"
            ):
                obj[key] = {"example": value}
            if key not in ["type", "properties", "description", "type"]:
                if not isinstance(value, dict):
                    obj[key] = {"example": value}
                else:
                    agregarLlaveExample(value)
            else:
                agregarLlaveExample(value)


def transaction_description(unit, domain, version, name, action, obj, labels, isProducer):
    obj["type"] = "object"
    obj["required"] = [
        labels('transaction.id'),
        labels('transaction.dateHour'),
        labels('transaction.name'),
        labels('transaction.action'),
        labels('transaction.dateStartProcess'),
        labels('transaction.dateEndProcess')

    ]
    properties = {}
    properties[f"{labels('transaction.id')}"] = {
        "description": f"{labels('transaction.id.description')}",
        "example": "41548017-7cde-4ab6-b352-7359c1c61245",
        "type": "string"
    }

    properties[f"{labels('transaction.dateHour')}"] = {
        "description": f"{labels('transaction.dateHour.description')}",
        "example": "2024/09/1112:36:12",
        "type": "string"
    }
    if isProducer:
        properties[f"{labels('transaction.name')}"] = {
            "description": f"{labels('transaction.name.description')}",
            # "example": f"{unit}-{domain}-V{version}-{name}".replace(" ", "-").upper(),
            "example": topic_name_template(unit, domain, version, name),
            "type": "string"
        }
    else:
        properties[f"{labels('transaction.name')}"] = {
            "description": f"{labels('transaction.name.description')}",
            "example": f"{unit}-{domain}-V{version}-{name}".replace(" ", "-").upper(),
            # "example": topic_name_template(unit, domain, version, name),
            "type": "string"
        }

    properties[f"{labels('transaction.action')}"] = {
        "description": f"{labels('transaction.action.description')}",
        "example": f"{action}".upper(),
        "type": "string"
    }

    properties[f"{labels('transaction.dateStartProcess')}"] = {
        "description": f"{labels('transaction.dateStartProcess.description')}",
        "example": "2024-01-15T11:16:29.584-UTC-6",
        "type": "string"
    }

    properties[f"{labels('transaction.dateEndProcess')}"] = {
        "description": f"{labels('transaction.dateEndProcess.description')}",
        "example": "2024-01-15T11:16:30.016-UTC-6",
        "type": "string"
    }

    obj["properties"] = properties


def agregarLlaveDescripcion(obj, labels):
    if isinstance(obj, dict):
        if "example" in obj:
            obj["description"] = labels("payload.default.description")
        for value in obj.values():
            agregarLlaveDescripcion(value, labels)
    elif isinstance(obj, list):
        for item in obj:
            agregarLlaveDescripcion(item, labels)

ASYNC_API_TYPE = {
    "str": "string",
    "int": "integer",
    "float": "number",
    "bool": "boolean",
    "list": "array",
    "NoneType": "string"
}

def agregarTipoDeExample(obj):
    if isinstance(obj, dict):
        for key, value in obj.items():
            if isinstance(value, dict) and "example" in value:
                example_value = value["example"]
                value["type"] = ASYNC_API_TYPE[builtins.type(example_value).__name__]
                value["example"] = example_value
            else:
                agregarTipoDeExample(value)
    elif isinstance(obj, list):
        for item in obj:
            agregarTipoDeExample(item)


def agregarFormatoSchemas(obj):
    print("mi objeto " + str(obj))
    if isinstance(obj, dict):
        for key, value in obj.items():
            if isinstance(value, dict):
                agregarFormatoSchemas(value)
                if "example" not in value:
                    if (
                        not ("type" in value and value["type"] == "array")
                        and not (
                            "items" in value
                            and "type" in value["items"]
                            and value["items"]["type"] == "object"
                        )
                        and not (
                            "type" in value
                            and value["type"] == "object"
                            and "properties" in value
                        )
                    ):
                        obj[key] = {
                            "type": "object",
                            "required": list(value.keys()),
                            "properties": value,
                        }


def agregaOrganizacionSchemas(obj):
    if isinstance(obj, dict):
        if "type" in obj and "description" in obj and "example" in obj:
            return {
                "type": obj["type"],
                "description": obj["description"],
                "example": obj["example"],
            }
        else:
            new_obj = {}
            for key, value in obj.items():
                new_obj[key] = agregaOrganizacionSchemas(value)
            return new_obj
    elif isinstance(obj, list):
        return [agregaOrganizacionSchemas(item) for item in obj]
    else:
        return obj

def _merge_keys(left: dict, right: dict):
    if not isinstance(right, dict) or not isinstance(left, dict):
        return
    for key in right.keys():
        if key not in left.keys():
            left[key] = right[key]
        else:
            merge_value = left.get(key, None)
            if merge_value is None:
                left[key] = right[key]
                continue
            _merge_keys(left[key], right[key])