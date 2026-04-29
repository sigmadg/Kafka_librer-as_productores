from confluent_kafka.admin import AdminClient, NewTopic, KafkaException

from ...utils.dict_utils import get_nested_value


# Función para crear tópicos en Kafka
def create_kafka_topics(admin_client:AdminClient, channels, default_partitions, default_replicas):

    # default_partition = kafka_binding_server.get("x-partitions")
    # default_replica = kafka_binding_server.get("x-replicas")

    topics = []
    for channel_name, channel_info in channels.items():
        partitions = get_nested_value(channel_info, "bindings.kafka.partitions", default_partitions)
        replicas = get_nested_value(channel_info, "bindings.kafka.replicas", default_replicas)

        topics.append(
            NewTopic(topic=channel_name, num_partitions=partitions, replication_factor=replicas))


    if topics:
        try:
            # Crear los tópicos en Kafka
            fs = admin_client.create_topics(new_topics=topics)

            # Comprobar los resultados de la creación de tópicos
            for topic, f in fs.items():
                try:
                    f.result()  # Si hubo un error, esta línea lo lanzará
                    print(f"Created Kafka topic: {topic}")
                except KafkaException as e:
                    print(f"Failed to create topic {topic}: {e}")
        except Exception as e:
            print(f"Failed to create topics: {e}")
