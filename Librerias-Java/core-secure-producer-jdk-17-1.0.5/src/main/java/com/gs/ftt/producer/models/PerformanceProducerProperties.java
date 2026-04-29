package com.gs.ftt.producer.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.model.ConnectionProperties;

@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@lombok.Getter
@lombok.Setter
@lombok.NoArgsConstructor
public class PerformanceProducerProperties extends ConnectionProperties {

  /**
	 * The Request timeout ms es el tiempo de espera configurado en el lado del
	 * cliente. REQUEST_TIMEOUT_MS_CONFIG = 31000
	 */
	protected Integer requestTimeoutMs = KafkaConstants.REQUEST_TIMEOUT_MS_CONFIG;
  /**
	 *
	 * La configuración de confirmación ACKs de Kafka que se usará al enviar
	 * mensajes al clúster de Kafka.
	 * El valor por defecto es {@link KafkaConstants#ACKS_CONFIG}.
	 */
	protected String acksConfig = KafkaConstants.ACKS_CONFIG;
	/**
	 *
	 * El tamaño máximo en bytes de cada partición en la que se puede dividir el
	 * lote de mensajes
	 * antes de que se envíen a Kafka. Se utiliza para garantizar que el envío no
	 * sea demasiado grande
	 * y para minimizar la sobrecarga de red. Por defecto, este valor es de 16 KB.
	 */
	protected Integer batchSizeConfig = KafkaConstants.BATCH_SIZE_CONFIG;
	/**
	 *
	 * Configuración del tamaño máximo en bytes de una solicitud de Kafka.
	 * El valor predeterminado es {@value KafkaConstants#MAX_REQUEST_SIZE_CONFIG}.
	 */
	protected Integer maxRequestSizeConfig = KafkaConstants.MAX_REQUEST_SIZE_CONFIG;
	/**
	 *
	 * Configuración para habilitar o deshabilitar el mecanismo de idempotencia en
	 * la producción de mensajes en el cliente de Kafka.
	 * Si se habilita, el cliente garantiza que los mensajes se envíen exactamente
	 * una vez en caso de fallos en la red o en los servidores.
	 * Si se deshabilita, los mensajes pueden duplicarse o perderse en caso de
	 * fallos.
	 */
	protected Boolean enableIdempotenceConfig = KafkaConstants.ENABLE_IDEMPOTENCE_CONFIG;
	/**
	 * Configuración que indica la cantidad máxima de memoria que se puede usar para
	 * el buffer de registros enviados
	 * por el productor. Esta propiedad está relacionada con la propiedad
	 * "batchSizeConfig", ya que el buffer de memoria
	 * se usa para almacenar registros antes de que se envíen en un lote según el
	 * tamaño especificado por "batchSizeConfig".
	 * Un valor más alto para esta propiedad puede aumentar el rendimiento al
	 * permitir que el productor almacene más registros
	 * en memoria antes de enviarlos, pero también puede aumentar el uso de memoria
	 * del productor. Por defecto, se usa el
	 * valor especificado en "KafkaConstants.BUFFER_MEMORY_CONFIG".
	 */
	protected Integer bufferMemoryConfig = KafkaConstants.BUFFER_MEMORY_CONFIG;

	/**
	 *
	 * Configuración del tiempo máximo que un consumidor de Kafka esperará a que se
	 * devuelvan los registros.
	 * El valor predeterminado se establece en "60000" milisegundos (60 segundos).
	 */

	protected Integer maxBlockMsConfig = KafkaConstants.MAX_BLOCK_MS_CONFIG;

	/**
	 *
	 * Configuración de tiempo máximo que puede esperar un productor antes de enviar
	 * un conjunto incompleto de registros.
	 */

	/**
	 * lingerMsConfig
	 */
	protected Integer lingerMsConfig = KafkaConstants.LINGER_MS_CONFIG;
	/**
	 *
	 * Algoritmo de compression
	 */

	/**
	 * lingerMsConfig
	 */
	protected String compressionType = KafkaConstants.SNAPPY;

}
