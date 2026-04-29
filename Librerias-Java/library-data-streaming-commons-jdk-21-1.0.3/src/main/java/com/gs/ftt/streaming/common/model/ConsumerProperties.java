package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.util.ErrorConsumerHandler;
import com.gs.ftt.streaming.common.util.LoggingConsumerHandler;
import com.gs.ftt.streaming.common.util.PropertiesUtil;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerInterceptor;
import org.apache.kafka.common.serialization.Deserializer;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;


@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@lombok.Setter
@lombok.Getter
@lombok.NoArgsConstructor
public class ConsumerProperties extends ConsumerClientProperties {
	/**
	 * Check if uses avro schema
	 */
	private boolean avro;
	/**
	 * Retries when trying to consume messages
	 */
	private Integer retries = KafkaConstants.DEFAULT_CONSUMER_RETRIES;
	/**
	 * Poll time for recovering messages
	 */
	private Long pollDurationTime = KafkaConstants.POLL_DURATION_TIME;
	/**
	 * worker threads
	 */
	private Integer workers = KafkaConstants.DEFAULT_WORKERS;

	/**
	 * The Group id es el grupo de consumidores al KafkaConsumer que pertenece la
	 * instancia.
	 * GROUP_ID_CONFIG = TP-CONSUMER
	 */
	private String groupId = KafkaConstants.GROUP_ID_CONFIG;

	/**
	 * The Key deserializer class especifica clases que puedan tomar una matriz de
	 * bytes y convertirla en un objeto Java.
	 * <p>
	 * KEY_DESERIALIZER_CLASS_CONFIG =
	 * org.apache.kafka.common.serialization.StringDeserializer
	 */
	private Class<? extends Deserializer<?>> keyDeserializerClass = KafkaConstants.KEY_DESERIALIZER_CLASS_CONFIG;
	/**
	 * The Value deserializer class especifica clases que puedan tomar una matriz de
	 * bytes y convertirla en un objeto Java.
	 * VALUE_DESERIALIZER_CLASS_CONFIG =
	 * org.apache.kafka.common.serialization.StringDeserializer
	 */
	private Class<? extends Deserializer<?>> valueDeserializerClass = KafkaConstants.VALUE_DESERIALIZER_CLASS_CONFIG;

	private Class<? extends ErrorConsumerHandler<?,?>> errorHandlerClass = LoggingConsumerHandler.class;
	/**
	 * consumer interceptors
	 */
	private List<Class<? extends ConsumerInterceptor<?,?>>> interceptors = Collections.emptyList();

	private String handlerMethod = null;
	@JsonIgnore
	private Class<?> handlerClass = null;
	@JsonIgnore
	private Method handler;
	private Boolean secure = false;


	public Properties getStreamProperties() {
		Properties properties = new Properties();
		properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", this.getBootstrapServers()));
		if (!this.getSecurityProtocol().isEmpty()) {
			this.addSecurityConfig(this.getSecurityProtocol(), properties);
		}
		return properties;
	}

	public Properties getProperties(String applicationId, String beanName) {
		Properties properties = new Properties();
		properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", this.getBootstrapServers()));
		//properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, this.getKeyDeserializerClass());
		//properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, this.getValueDeserializerClass());
		properties.put(ConsumerConfig.GROUP_ID_CONFIG, String.format("%s-%s",this.getGroupId(), applicationId));
		if(beanName != null) {
			properties.put(ConsumerConfig.CLIENT_ID_CONFIG, String.format("%s-%s",applicationId, beanName));
		}
		properties.put(ConsumerConfig.REQUEST_TIMEOUT_MS_CONFIG, this.getRequestTimeoutMs());
		properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, this.isEnableAutoCommit());
		properties.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, this.getSessionTimeoutMs());
		properties.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, this.getIsolationLevel());
		properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, this.getAutoOffsetReset());
		properties.put(ConsumerConfig.MAX_PARTITION_FETCH_BYTES_CONFIG, this.getMaxPartitionFetchBytes());
		properties.put(ConsumerConfig.FETCH_MAX_BYTES_CONFIG, this.getFetchMaxBytes());
		properties.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, this.getFetchMinBytes());
		properties.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, this.getFetchMaxWaitMs());
		properties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, this.getMaxPollRecords());
		properties.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, this.getMaxPollIntervalMs());
		properties.put(ConsumerConfig.INTERCEPTOR_CLASSES_CONFIG, this.getInterceptors());

		for (Map.Entry<String, String> customProperty : this.getCustomProperties().entrySet()) {
			PropertiesUtil.putIfNotNull(
					properties, customProperty.getKey(), customProperty.getValue()
			);
		}

		if (!this.getSecurityProtocol().isEmpty()) {
			this.addSecurityConfig(this.getSecurityProtocol(), properties);
		}
		return properties;
	}

}
