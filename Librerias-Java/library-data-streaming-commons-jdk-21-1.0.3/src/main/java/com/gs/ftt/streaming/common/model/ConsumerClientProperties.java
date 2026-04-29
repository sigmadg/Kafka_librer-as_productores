package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.streaming.common.constant.KafkaConstants;

@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@lombok.Setter
@lombok.Getter
@lombok.NoArgsConstructor
public class ConsumerClientProperties extends ConnectionProperties {
  /**
	 * The Request timeout ms es el tiempo de espera configurado en el lado del
	 * cliente.
	 * REQUEST_TIMEOUT_MS_CONFIG = 31000
	 */
	private Integer requestTimeoutMs = KafkaConstants.REQUEST_TIMEOUT_MS_CONFIG;
	/**
	 * The Enable auto commit.
	 */
	private boolean enableAutoCommit = KafkaConstants.ENABLE_AUTO_COMMIT_CONFIG;
	/**
	 * The Session timeout ms es la cantidad de tiempo que un consumidor puede estar
	 * fuera de contacto con los corredores mientras aún se le considera vivo tiene
	 * un valor predeterminado de 10 segundos.
	 * SESSION_TIMEOUT_MS_CONFIG = 30000
	 */
	private Integer sessionTimeoutMs = KafkaConstants.SESSION_TIMEOUT_MS_CONFIG;
	/**
	 * The Isolation level solo tiene un impacto en el consumidor si los temas de
	 * los que consume contienen registros escritos mediante un productor
	 * transaccional.
	 * ISOLATION_LEVEL_CONFIG = read_uncommitted
	 */
	private String isolationLevel = KafkaConstants.ISOLATION_LEVEL_CONFIG;
	/**
	 * The Auto offset reset controla el comportamiento del consumidor cuando
	 * comienza a leer una partición para la que no tiene un desplazamiento
	 * comprometido o si el desplazamiento comprometido que tiene no es válido.
	 * AUTO_OFFSET_RESET_CONFIG = latest
	 */
	private String autoOffsetReset = KafkaConstants.AUTO_OFFSET_RESET_CONFIG;
	/**
	 * The Max partition fetch bytes.
	 */
	private Integer maxPartitionFetchBytes = KafkaConstants.MAX_PARTITION_FETCH_BYTES_CONFIG;
	/**
	 * The Fetch max bytes controla el número máximo de bytes que devolverá el
	 * servidor por partición.
	 * FETCH_MAX_BYTES_CONFIG = 10485760
	 */
	private Integer fetchMaxBytes = KafkaConstants.FETCH_MAX_BYTES_CONFIG;
	/**
	 * The Fetch min bytes permite que un consumidor especifique la cantidad mínima
	 * de datos que desea recibir del intermediario al obtener registros.
	 * FETCH_MIN_BYTES_CONFIG = 16384
	 */
	private Integer fetchMinBytes = KafkaConstants.FETCH_MIN_BYTES_CONFIG;
	/**
	 * The Fetch max wait ms indica a Kafka que espere hasta que tenga suficientes
	 * datos para enviar antes de responder al consumidor.
	 * FETCH_MAX_WAIT_MS_CONFIG = 10000
	 */
	private Integer fetchMaxWaitMs = KafkaConstants.FETCH_MAX_WAIT_MS_CONFIG;
	/**
	 * The Max poll records controla la cantidad máxima de registros que
	 * poll() devolverá una sola llamada.
	 * MAX_POLL_RECORDS_CONFIG = 500
	 */
	private Integer maxPollRecords = KafkaConstants.MAX_POLL_RECORDS_CONFIG;
	/**
	 * The Max poll interval ms maneja demoras más largas entre el sondeo de nuevos
	 * registros.
	 * MAX_POLL_INTERVAL_MS_CONFIG = 300000
	 */
	private Integer maxPollIntervalMs = KafkaConstants.MAX_POLL_INTERVAL_MS_CONFIG;
}
