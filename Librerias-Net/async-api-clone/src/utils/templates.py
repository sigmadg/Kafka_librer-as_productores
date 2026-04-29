def full_topic_name_template(unit: str, domain: str, version: int, topic_name: str, action: str) -> str:
    topic = f"TP-{unit}-{domain}-V{version}-{topic_name}-{action}".upper()
    return topic.replace(" ", "-")

def topic_name_template(unit: str, domain: str, version: int, topic_name: str) -> str:
    topic = f"{unit}-{domain}-V{version}-{topic_name}".upper()
    return topic.replace(" ", "-")