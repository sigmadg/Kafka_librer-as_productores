package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.util.PropertiesUtil;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.config.SslConfigs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@lombok.Getter
@lombok.Setter
@lombok.NoArgsConstructor
public class ConnectionProperties {
	/**
	 * algorithm
	 */
	private String algorithm;

	/**
	 * keyClass
	 */
	private Class<?> keyClass = String.class;

	/**
	 * valueClass
	 */
	private Class<?> valueClass;
	/**
	 * kafka topic action
	 */
	private String action;

	/**
	 * Bean name
	 */
	private String name;
	/**
	 * topic for consumption task
	 */
	private String topic;

	/**
	 *
	 * Especifica la lista de servidores que se utilizarán como puntos de entrada
	 * iniciales para conectarse a un clúster de Kafka.
	 * Los servidores especificados en esta propiedad se utilizan para descubrir y
	 * conectarse a otros nodos del clúster de Kafka.
	 * La lista debe especificarse como una cadena de texto que contiene uno o
	 * varios nombres de host y números de puerto separados por comas.
	 * Por ejemplo, "host1:port1,host2:port2,host3:port3".
	 * Si un servidor de la lista no está disponible, el cliente de Kafka intentará
	 * conectarse a otro servidor de la lista.
	 *
	 * @see <a href=
	 *      "https://kafka.apache.org/documentation/#bootstrap.servers">Bootstrap
	 *      servers documentation</a>
	 */
	private List<String> bootstrapServers = KafkaConstants.BOOTSTRAP_SERVERS_CONFIG;

	/**
	 * The Security protocol tipo de protocolo de seguridad. securityProtocol = SSL
	 */
	protected String securityProtocol = "";
	/**
	 * The Truststore location es la vía de acceso completa a un almacén de claves.
	 * truststoreLocation = truststoreLocation
	 */
	protected String sslTruststoreLocation;
	/**
	 * The Truststore password es la contraseña del almacén de confianza.
	 * truststorePassword = changeit
	 */
	protected String sslTruststorePassword;

	/**
	 * The Ssl keystore location es la vía de acceso completa a un almacén de
	 * claves. kafka.client.keystore.jks
	 */
	protected String sslKeystoreLocation;
	/**
	 * The Ssl keystore password es la contraseña del almacén de claves.
	 * sslKeystorePassword = 123456
	 */
	protected String sslKeystorePassword;
	/**
	 * The Ssl key password es la contraseña de clave privada en el archivo de
	 * almacén de claves. sslKeyPassword = 123456
	 */
	protected String sslKeyPassword;

	/**
	 *
	 * Especifica el mecanismo de autenticación SASL (Simple Authentication and
	 * Security Layer) que se utilizará para la conexión con un clúster de Kafka.
	 * SASL es un marco de autenticación estándar utilizado en una amplia gama de
	 * aplicaciones de red. El mecanismo de autenticación SASL define un conjunto de
	 * reglas para que un cliente y un servidor puedan autenticarse entre sí
	 * utilizando un protocolo común. El valor de esta propiedad representa el
	 * nombre del mecanismo de autenticación SASL que se utilizará. Por ejemplo,
	 * algunos de los mecanismos de autenticación SASL más comunes incluyen PLAIN,
	 * DIGEST-MD5, CRAM-MD5 y GSSAPI.
	 *
	 * @see <a href="https://tools.ietf.org/html/rfc4422">RFC 4422: Simple
	 *      Authentication and Security Layer (SASL)</a>
	 * @see <a href="https://kafka.apache.org/documentation/#security_sasl">Kafka
	 *      SASL documentation</a>
	 */
	protected String saslMechanism;

	private String saslKerberosServiceName;

	/**
	 * Esta propiedad se utiliza en el contexto de autenticación SASL para
	 * especificar la configuración del módulo de autenticación JAAS utilizado para
	 * la autenticación. JAAS es un marco de autenticación y autorización de Java
	 * que proporciona un conjunto de API para autenticar y autorizar a los usuarios
	 * en aplicaciones Java.
	 *
	 */

	protected String saslJaasConfig;
	/**
	 *
	 */

	protected Class<?> saslClientCallbackHandlerClass;

	protected Map<String, String> customProperties = new HashMap<>();

	public void addSecurityConfig(String securityProtocol, Properties properties){
		properties.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, securityProtocol);
		switch(securityProtocol) {
			case KafkaConstants.SECURITY_PROTOCOL_CONFIG_SSL:
				this.addSslProperties(properties);
				break;
			case KafkaConstants.SECURITY_PROTOCOL_CONFIG_SASL_PLAIN_TEXT:
				this.addSaslProperties(properties);
				break;
			case KafkaConstants.SECURITY_PROTOCOL_CONFIG_SASL:
				this.addSslProperties(properties);
				this.addSaslProperties(properties);
				break;
			default:
				break;
		}
	}

	public void addSslProperties(Properties properties){
		PropertiesUtil.putIfNotNull(
				properties, SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, this.getSslTruststoreLocation()
		);
		PropertiesUtil.putIfNotNull(
				properties, SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, this.getSslTruststoreLocation()
		);
		PropertiesUtil.putIfNotNull(
				properties, SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, this.getSslTruststorePassword()
		);
		PropertiesUtil.putIfNotNull(
				properties, SslConfigs.SSL_KEYSTORE_LOCATION_CONFIG, this.getSslKeystoreLocation()
		);
		PropertiesUtil.putIfNotNull(
				properties, SslConfigs.SSL_KEYSTORE_PASSWORD_CONFIG, this.getSslKeystorePassword()
		);
		PropertiesUtil.putIfNotNull(
				properties, SslConfigs.SSL_KEY_PASSWORD_CONFIG, this.getSslKeyPassword()
		);
	}

	public void addSaslProperties(Properties properties){
		PropertiesUtil.putIfNotNull(
				properties, SaslConfigs.SASL_MECHANISM, this.getSaslMechanism()
		);
		PropertiesUtil.putIfNotNull(
				properties, SaslConfigs.SASL_JAAS_CONFIG, this.getSaslJaasConfig()
		);

		PropertiesUtil.putIfNotNull(
				properties, SaslConfigs.SASL_CLIENT_CALLBACK_HANDLER_CLASS, this.getSaslClientCallbackHandlerClass()
		);

		if(KafkaConstants.GSSAPI.equals(this.getSaslMechanism())){
			PropertiesUtil.putIfNotNull(
					properties, SaslConfigs.SASL_KERBEROS_SERVICE_NAME, this.getSaslKerberosServiceName()
			);
		}
	}

}
