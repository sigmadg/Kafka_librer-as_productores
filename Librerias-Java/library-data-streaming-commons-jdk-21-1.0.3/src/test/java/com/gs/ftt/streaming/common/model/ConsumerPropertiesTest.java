package com.gs.ftt.streaming.common.model;

import com.gs.ftt.streaming.common.constant.KafkaConstants;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@ExtendWith(MockitoExtension.class)
public class ConsumerPropertiesTest {

  @Test
  void testConsumerProperties(){
    ConsumerProperties consumerProperties = new ConsumerProperties();
    Map<String, String> customProperties = new HashMap<>();
    customProperties.put("my-custom-key", "my-custom-value");
    consumerProperties.setCustomProperties(customProperties);
    Properties properties = consumerProperties.getProperties("my-application-id", null);
    Assertions.assertThat(properties.get("bootstrap.servers")).isEqualTo("localhost:9092");
    Assertions.assertThat(properties.get("my-custom-key")).isEqualTo("my-custom-value");
  }

  @Test
  void testConsumerPropertiesSsl(){
    ConsumerProperties consumerProperties = new ConsumerProperties();
    consumerProperties.setSecurityProtocol(KafkaConstants.SECURITY_PROTOCOL_CONFIG_SSL);
    consumerProperties.getProperties("x", null);
  }


  @Test
  void testConsumerPropertiesSasl(){
    ConsumerProperties consumerProperties = new ConsumerProperties();
    consumerProperties.setSecurityProtocol(KafkaConstants.SECURITY_PROTOCOL_CONFIG_SASL);
    consumerProperties.setSaslMechanism(KafkaConstants.GSSAPI);
    consumerProperties.getProperties("x", null);
  }

  @Test
  void testConsumerPropertiesSaslPlain(){
    ConsumerProperties consumerProperties = new ConsumerProperties();
    consumerProperties.setSecurityProtocol(KafkaConstants.SECURITY_PROTOCOL_CONFIG_SASL_PLAIN_TEXT);
    consumerProperties.getProperties("x", null);
  }

}
