package com.gs.ftt.streaming.common.model;

import com.gs.ftt.streaming.common.constant.KafkaConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.config.SslConfigs;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Properties;

@ExtendWith(MockitoExtension.class)
@Slf4j
class CustomPropertiesTest {

  @Test
  void testConsumerProperties() {

    ConsumerProperties m1 = new ConsumerProperties();
    ConsumerProperties m2 = new ConsumerProperties();

    m2.setName(m1.getName());
    m2.setTopic(m1.getTopic());
    m2.setValueClass(m1.getValueClass());
    m2.setRetries(m1.getRetries());
    m2.setBootstrapServers(m1.getBootstrapServers());
    m2.setKeyDeserializerClass(m1.getKeyDeserializerClass());
    m2.setValueDeserializerClass(m1.getValueDeserializerClass());
    m2.setGroupId(m1.getGroupId());
    m2.setRequestTimeoutMs(m1.getRequestTimeoutMs());
    m2.setEnableAutoCommit(m1.isEnableAutoCommit());
    m2.setSessionTimeoutMs(m1.getSessionTimeoutMs());
    m2.setIsolationLevel(m1.getIsolationLevel());
    m2.setAutoOffsetReset(m1.getAutoOffsetReset());
    m2.setMaxPartitionFetchBytes(m1.getMaxPartitionFetchBytes());
    m2.setFetchMaxBytes(m1.getFetchMaxBytes());
    m2.setFetchMinBytes(m1.getFetchMinBytes());
    m2.setFetchMaxWaitMs(m1.getFetchMaxWaitMs());
    m2.setMaxPollRecords(m1.getMaxPollRecords());
    m2.setMaxPollIntervalMs(m1.getMaxPollIntervalMs());
    m2.setSecurityProtocol(m1.getSecurityProtocol());
    m2.setSslTruststoreLocation(m1.getSslTruststoreLocation());
    m2.setSslTruststorePassword(m1.getSslTruststorePassword());
    m2.setSslKeystoreLocation(m1.getSslKeystoreLocation());
    m2.setSslKeystorePassword(m1.getSslKeystorePassword());
    m2.setSslKeyPassword(m1.getSslKeyPassword());
    m2.setSaslMechanism(m1.getSaslMechanism());
    m2.setSaslJaasConfig(m1.getSaslJaasConfig());
    m2.setInterceptors(m1.getInterceptors());
    m2.setSaslClientCallbackHandlerClass(m1.getSaslClientCallbackHandlerClass());

    Assertions.assertThat(m1).isEqualToComparingFieldByFieldRecursively(m2);


  }


  @Test
  public void testStreamProperties() {
    ConsumerProperties m1 = new ConsumerProperties();
    Properties properties = m1.getStreamProperties();
    Assertions.assertThat(properties.getProperty(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG)).isNull();

  }

  @Test
  public void testProperties() {
    ConsumerProperties m1 = new ConsumerProperties();

    Properties properties = m1.getProperties("application-id", "beanName");
    Assertions.assertThat(properties.getProperty(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG)).isNull();

  }

  @Test
  public void testPropertiesSecureSsl() {
    ConsumerProperties m1 = new ConsumerProperties();

    m1.setSecurityProtocol(KafkaConstants.SECURITY_PROTOCOL_CONFIG_SSL);
    m1.setSslTruststoreLocation("SslTruststoreLocation");
    m1.setSslTruststorePassword("SslTruststorePassword");
    m1.setSslKeystoreLocation("SslKeystoreLocation");
    m1.setSslKeystorePassword("SslKeystorePassword");
    m1.setSslKeyPassword("SslKeyPassword");
    Properties properties = m1.getProperties("application-id", "beanName");
    Assertions.assertThat(properties.getProperty(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG)).isNotNull();
  }

  @Test
  public void testPropertiesSecureSasl() {
    ConsumerProperties m1 = new ConsumerProperties();

    m1.setSecurityProtocol(KafkaConstants.SECURITY_PROTOCOL_CONFIG_SASL);
    m1.setSaslMechanism("SaslMechanism");
    m1.setSaslJaasConfig("SaslJaasConfig");
    m1.setSaslClientCallbackHandlerClass(String.class);

    Properties properties = m1.getProperties("application-id", "beanName");
    Assertions.assertThat(properties.getProperty(SaslConfigs.SASL_MECHANISM)).isNotNull();

  }

  @Test
  public void testPropertiesSecureMadeUp() {
    ConsumerProperties m1 = new ConsumerProperties();
    m1.setSecurityProtocol("FAKE SECURITY CONFIG");

    Properties properties = m1.getProperties("application-id", "beanName");
    Assertions.assertThat(properties.getProperty(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG)).isNotNull();

  }

  @Test
  public void testStreamPropertiesSecureMadeUp() {
    ConsumerProperties m1 = new ConsumerProperties();
    m1.setSecurityProtocol("FAKE SECURITY CONFIG");

    Properties properties = m1.getStreamProperties();
    Assertions.assertThat(properties.getProperty(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG)).isNotNull();

  }



}
