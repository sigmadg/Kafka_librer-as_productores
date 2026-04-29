from ...utils import kebab_to_cammel, kebab_dot_sep
from ...constants import CLASS_OPERATION_NAME, SCHEMA_REGISTRY
import re


pattern = re.compile("^TP-([a-zA-Z\-\d]+)-(V[\d]{1,2})+-([a-zA-Z\-\d]+)$")

def topic_2_namespace(topic, implementation, **kwargs):
    lang = kwargs.get("lang")
    groups = pattern.findall(topic)
    if len(groups) != 1 or len(groups[0]) != 3:
        raise Exception(f"Invalid topic exception {topic}")
    business_unit, version, domain = groups[0]
    class_name = kebab_to_cammel(domain)
    business_unit, domain = kebab_dot_sep(business_unit), kebab_dot_sep(domain)
    namespace = ".".join(["com", "gs", business_unit, version.lower(), "model", domain])
    if implementation == SCHEMA_REGISTRY:
        subject = "-".join([topic, "value"])
    else:
        subject = topic
    class_name = f"{namespace}.{class_name}"
    operation = f"{namespace}.{CLASS_OPERATION_NAME[lang]}"
    return subject, namespace, class_name, operation
