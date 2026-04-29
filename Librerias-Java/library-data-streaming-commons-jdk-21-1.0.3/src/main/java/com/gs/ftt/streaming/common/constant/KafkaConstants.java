package com.gs.ftt.streaming.common.constant;

import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.List;

public final class KafkaConstants {
  public static final String DEFAULT_SECURITY_TOPIC = "TP-SEGURIDAD-LLAVES-ADD";
  public static final Integer DEFAULT_WORKERS = 1;
  public static final List<String> BOOTSTRAP_SERVERS_CONFIG = List.of("localhost:9092");
  public static final String GROUP_ID_CONFIG = "unnamed-kafka-consumer";
  public static final Class<? extends Deserializer<?>> KEY_DESERIALIZER_CLASS_CONFIG = StringDeserializer.class;
  public static final Class<? extends Deserializer<?>> VALUE_DESERIALIZER_CLASS_CONFIG = StringDeserializer.class;
  public static final int REQUEST_TIMEOUT_MS_CONFIG = 31000;
  public static final boolean ENABLE_AUTO_COMMIT_CONFIG = false;
  public static final int SESSION_TIMEOUT_MS_CONFIG = 30000;
  public static final String ISOLATION_LEVEL_CONFIG = "read_committed";
  public static final String AUTO_OFFSET_RESET_CONFIG = "latest";
  public static final int MAX_PARTITION_FETCH_BYTES_CONFIG = 10_485_760;
  public static final int FETCH_MAX_BYTES_CONFIG = 104_857_600;
  public static final int FETCH_MIN_BYTES_CONFIG = 16384;
  public static final int FETCH_MAX_WAIT_MS_CONFIG = 1000;
  public static final int MAX_POLL_RECORDS_CONFIG = 500;
  public static final int MAX_POLL_INTERVAL_MS_CONFIG = 300_000;
  public static final String SECURITY_PROTOCOL_CONFIG_SSL = "SSL";
  public static final String SECURITY_PROTOCOL_CONFIG_SASL = "SASL_SSL";
  public static final String SECURITY_PROTOCOL_CONFIG_SASL_PLAIN_TEXT = "SASL_PLAINTEXT";
  public static final Class<StringSerializer> KEY_SERIALIZER_CLASS_CONFIG = StringSerializer.class;
  public static final Class<StringSerializer> VALUE_SERIALIZER_CLASS_CONFIG = StringSerializer.class;
  public static final int MAX_BLOCK_MS_CONFIG = 30000;
  public static final String ACKS_CONFIG = "all";
  public static final int BATCH_SIZE_CONFIG = 16384;
  public static final int MAX_REQUEST_SIZE_CONFIG = 1_048_576;
  public static final Boolean ENABLE_IDEMPOTENCE_CONFIG = true;
  public static final int BUFFER_MEMORY_CONFIG = 32_435_200;
  public static final int LINGER_MS_CONFIG = 0;
  public static final String CONSUMER_GLOBAL_CONFIG_PREFIX = "global-consumer";
  public static final String PRODUCER_GLOBAL_CONFIG_PREFIX = "global-producer";
  public static final String SECURE_CONSUMER_CONFIG_PREFIX = "secure-consumer";
  public static final String SECURE_PRODUCER_CONFIG_PREFIX = "secure-producer";
  public static final String AES = "AES";
  public static final String RSA = "RSA";
  public static final String FPE = "FPE";
  public static final String SNAPPY = "snappy";
  public static final String SCHEMA_REGISTRY_URL_CONFIG = "schema.registry.url";
  public static final String STICKY_ASSIGNOR = "org.apache.kafka.clients.consumer.CooperativeStickyAssignor";
  public static final String NO_KEYS_FLAG = "__no_keys";
  public static final String NO_KEYS_MESSAGE = "There are no key associated with this producer";
  public static final Integer DEFAULT_CONSUMER_RETRIES = 3;
  public static final String POLL_DURATION = "poll-duration-time";
  public static final Long POLL_DURATION_TIME = 100L;
  public static final String GSSAPI = "GSSAPI";
  private KafkaConstants(){
    // empty
  }
}
