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
    # Función helper para obtener traducción con fallback
    def get_label(key, default=None):
        try:
            result = labels(key)
            # Si gettext no encuentra traducción, devuelve el key original
            # Si el resultado es igual al key y hay un default, usar default
            # Esto evita usar strings como 'transaction.id' como claves
            if result == key:
                if default:
                    return default
                # Si no hay default y el resultado es igual al key, devolver el key
                # pero solo si no contiene puntos (que indican una clave anidada)
                if '.' in key:
                    # Extraer la última parte después del último punto
                    return key.split('.')[-1]
            return result
        except Exception as e:
            # Si hay una excepción, usar default o la última parte del key
            if default:
                return default
            if '.' in key:
                return key.split('.')[-1]
            return key
    
    # Valores por defecto para las traducciones
    default_labels = {
        'transaction.id': 'id',
        'transaction.dateHour': 'fechaHora',
        'transaction.name': 'nombre',
        'transaction.action': 'accion',
        'transaction.dateStartProcess': 'fechaInicioProceso',
        'transaction.dateEndProcess': 'fechaFinProceso',
        'transaction.id.description': 'Identificador único de la transacción',
        'transaction.dateHour.description': 'Fecha y hora de la transacción',
        'transaction.name.description': 'Nombre de la transacción',
        'transaction.action.description': 'Acción de la transacción',
        'transaction.dateStartProcess.description': 'Fecha de inicio del proceso',
        'transaction.dateEndProcess.description': 'Fecha de fin del proceso'
    }
    
    obj["type"] = "object"
    obj["required"] = [
        get_label('transaction.id', default_labels.get('transaction.id')),
        get_label('transaction.dateHour', default_labels.get('transaction.dateHour')),
        get_label('transaction.name', default_labels.get('transaction.name')),
        get_label('transaction.action', default_labels.get('transaction.action')),
        get_label('transaction.dateStartProcess', default_labels.get('transaction.dateStartProcess')),
        get_label('transaction.dateEndProcess', default_labels.get('transaction.dateEndProcess'))
    ]
    properties = {}
    
    id_key = get_label('transaction.id', default_labels.get('transaction.id'))
    properties[id_key] = {
        "description": get_label('transaction.id.description', default_labels.get('transaction.id.description')),
        "example": "41548017-7cde-4ab6-b352-7359c1c61245",
        "type": "string"
    }

    dateHour_key = get_label('transaction.dateHour', default_labels.get('transaction.dateHour'))
    properties[dateHour_key] = {
        "description": get_label('transaction.dateHour.description', default_labels.get('transaction.dateHour.description')),
        "example": "2024/09/1112:36:12",
        "type": "string"
    }
    
    name_key = get_label('transaction.name', default_labels.get('transaction.name'))
    if isProducer:
        properties[name_key] = {
            "description": get_label('transaction.name.description', default_labels.get('transaction.name.description')),
            "example": topic_name_template(unit, domain, version, name),
            "type": "string"
        }
    else:
        properties[name_key] = {
            "description": get_label('transaction.name.description', default_labels.get('transaction.name.description')),
            "example": f"{unit}-{domain}-V{version}-{name}".replace(" ", "-").upper(),
            "type": "string"
        }

    action_key = get_label('transaction.action', default_labels.get('transaction.action'))
    properties[action_key] = {
        "description": get_label('transaction.action.description', default_labels.get('transaction.action.description')),
        "example": f"{action}".upper(),
        "type": "string"
    }

    dateStart_key = get_label('transaction.dateStartProcess', default_labels.get('transaction.dateStartProcess'))
    properties[dateStart_key] = {
        "description": get_label('transaction.dateStartProcess.description', default_labels.get('transaction.dateStartProcess.description')),
        "example": "2024-01-15T11:16:29.584-UTC-6",
        "type": "string"
    }

    dateEnd_key = get_label('transaction.dateEndProcess', default_labels.get('transaction.dateEndProcess'))
    properties[dateEnd_key] = {
        "description": get_label('transaction.dateEndProcess.description', default_labels.get('transaction.dateEndProcess.description')),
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