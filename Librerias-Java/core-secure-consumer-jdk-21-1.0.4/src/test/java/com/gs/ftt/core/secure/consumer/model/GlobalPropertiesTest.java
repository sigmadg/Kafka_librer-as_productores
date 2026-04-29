package com.gs.ftt.core.secure.consumer.model;

import com.gs.ftt.core.secure.consumer.exception.SecureConsumerConfigException;
import org.apache.kafka.streams.StreamsConfig;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Properties;

@ExtendWith(MockitoExtension.class)
public class GlobalPropertiesTest {

  @Test
  public void testGlobalProperties() {
    GlobalProperties globalProperties = new GlobalProperties();
    globalProperties.setApplicationId("my-application-id");
    globalProperties.setDefaultConsumerProperties(new com.gs.ftt.streaming.common.model.ConsumerProperties());
    Properties properties = globalProperties.getStreamProperties();
    Assertions.assertThat(properties.get(StreamsConfig.APPLICATION_ID_CONFIG)).isEqualTo("my-application-id");
  }

  @Test
  public void errorGlobalProperties() {
    GlobalProperties globalProperties = new GlobalProperties();
    globalProperties.setDefaultConsumerProperties(new com.gs.ftt.streaming.common.model.ConsumerProperties());
    Assertions.assertThatExceptionOfType(SecureConsumerConfigException.class).isThrownBy(()->
        globalProperties.getStreamProperties()).withMessage("The applicationId is not set in the GlobalProperties");
  }



}
