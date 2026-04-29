package com.gs.ftt.producer.configuration;

import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.producer.models.GlobalProducerProperties;
import com.gs.ftt.producer.models.ProducerProperties;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

/**
 * SecureProducerConfiguration
 */
@Slf4j
@SpringBootTest
@ContextConfiguration(classes = ObjectMapperConfigTest.class)
@TestPropertySource(locations={"classpath:test.properties"})
public class ConfigReaderTest {

  @Autowired
  private Environment environment;

  private ConfigReader configReader;

  @BeforeEach
  public void setUp() {
    this.configReader = new BeanRegistryConfig()
        .configReader(environment, new SourcesUtil(environment));
  }

  /*
    * Test to validate the configuration of the producer
   */
  @Test
  public void testTransaccion(){
    GlobalProducerProperties globalProperties = configReader.getGlobalConfig();
   // Assertions.assertThat(configReader.getProducers()).contains("cifrado");
    ProducerProperties producerConfig = configReader.getBeanConfig("cifrado");

    Assertions.assertThat(globalProperties.getProducerProperties().getAlgorithm()).isEqualTo("AES");
    Assertions.assertThat(globalProperties.getProducerProperties().getBootstrapServers()).isEqualTo(List.of("localhost:9093"));
    Assertions.assertThat(globalProperties.isConsumerKeysEnabled()).isTrue();


    Assertions.assertThat(producerConfig.getAlgorithm()).isEqualTo("AES");
    Assertions.assertThat(producerConfig.getBootstrapServers()).isEqualTo(List.of("localhost:9093"));
  }

  @Test
  public void producerNotConfiguredTest(){
    Assertions.assertThatExceptionOfType(SecureProducerConfigException.class).isThrownBy(()->{
      configReader.getBeanConfig("doesn't exist");
    });
  }



  @Test
  public void validateGlobalConfigTest(){

    try {
      this.configReader = new BeanRegistryConfig()
              .configReader(null, null);

    }
    catch (RuntimeException e) {
      Assertions.assertThat(e).isInstanceOf(SecureProducerConfigException.class);
    }
  }


}
