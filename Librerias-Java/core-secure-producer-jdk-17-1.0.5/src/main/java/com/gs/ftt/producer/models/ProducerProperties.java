package com.gs.ftt.producer.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.producer.util.LoggingHandler;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.util.PropertiesUtil;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.common.serialization.Serializer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * <b>KafkaProperties.java</b>
 *
 * @version: Monitor Cluster 1.0
 * @descripcion: Esta clase define las kafkaPropiedades necesarias para la
 *               configuración de la conexión a Kafka. Está anotada
 *               con @ConfigurationProperties para indicar que sus valores serán
 *               cargados desde un archivo de configuración. También cuenta con
 *               la anotación @Primary, lo que significa que si hay múltiples
 *               beans que cumplen con el tipo requerido, se usará este bean
 *               como el principal.
 * @author: Miguel Albores, Desarrollador
 */
@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@lombok.Getter
@lombok.Setter
@lombok.NoArgsConstructor
public class ProducerProperties extends PerformanceProducerProperties {
	/**
	 * The Key deserializer class especifica clases que puedan tomar una matriz de
	 * bytes y convertirla en un objeto Java.
	 * <p>
	 * KEY_DESERIALIZER_CLASS_CONFIG =
	 * org.apache.kafka.common.serialization.StringDeserializer
	 */
	private Class<? extends Serializer<?>> keySerializerClass = KafkaConstants.KEY_SERIALIZER_CLASS_CONFIG;
	/**
	 * The Value deserializer class especifica clases que puedan tomar una matriz de
	 * bytes y convertirla en un objeto Java. VALUE_DESERIALIZER_CLASS_CONFIG =
	 * org.apache.kafka.common.serialization.StringDeserializer
	 */
	private Class<? extends Serializer<?>> valueSerializerClass = KafkaConstants.VALUE_SERIALIZER_CLASS_CONFIG;
	/**
	 * The Group id es el grupo de consumidores al KafkaConsumer que pertenece la
	 * instancia. GROUP_ID_CONFIG = TP-CONSUMER
	 */
	private String clientId;

	/**
	 * interceptors
	 */
	private List<Class<? extends ProducerInterceptor<?,?>>> interceptors = new ArrayList<>();

	/**
	 * handlerClass
	 */
	private Class<? extends ErrorHandler<?>> errorHandlerClass = LoggingHandler.class;
	/**
	 * SUCCESS HANDLER CLASS
	 */
	private Class<? extends SuccessHandler<?, ?>> successHandlerClass;
	/**
	 * RETRANSMISSION FLOW
	 */
	private Boolean retransmission = false;
	/**
	 * Immutable process
	 */
	private Boolean immutable = false;

	public void addInterceptor(int index, Class<? extends ProducerInterceptor<?,?>> interceptor){
		this.interceptors.add(index, interceptor);
	}

	public Properties getPropertiesProducer() {
		Properties properties = new Properties();

		properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", this.getBootstrapServers()));
		properties.put(ProducerConfig.CLIENT_ID_CONFIG, this.getClientId());
		properties.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, this.getRequestTimeoutMs());
		properties.put(ProducerConfig.ACKS_CONFIG, this.getAcksConfig());
		properties.put(ProducerConfig.BATCH_SIZE_CONFIG, this.getBatchSizeConfig());
		properties.put(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, this.getMaxRequestSizeConfig());
		properties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, this.getEnableIdempotenceConfig());
		properties.put(ProducerConfig.BUFFER_MEMORY_CONFIG, this.getBufferMemoryConfig());
		properties.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, this.getMaxBlockMsConfig());
		properties.put(ProducerConfig.LINGER_MS_CONFIG, this.getLingerMsConfig());
		properties.put(ProducerConfig.INTERCEPTOR_CLASSES_CONFIG, this.getInterceptors());
		properties.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, this.getCompressionType());

		for (Map.Entry<String, String> customProperty : this.getCustomProperties().entrySet()) {
			PropertiesUtil.putIfNotNull(
					properties, customProperty.getKey(), customProperty.getValue()
			);
		}


		if (!this.getSecurityProtocol().isEmpty()) {
			String protocol = this.getSecurityProtocol();
			properties.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, protocol);
			this.addSecurityConfig(protocol, properties);
		}
		return properties;
	}

}
