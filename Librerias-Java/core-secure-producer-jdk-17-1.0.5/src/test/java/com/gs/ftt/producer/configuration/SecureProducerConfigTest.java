
package com.gs.ftt.producer.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.producer.models.GlobalProducerProperties;
import com.gs.ftt.producer.models.ProducerProperties;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;
import org.springframework.core.task.TaskExecutor;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
@Slf4j
@SpringBootTest
@ContextConfiguration(classes = ObjectMapperConfigTest.class)
@TestPropertySource(locations={"classpath:test.properties"})
public class SecureProducerConfigTest {


  private SecureProducerConfiguration secureProducerConfiguration;

  @Autowired
  private BeanFactory beanFactory;

  @MockBean
  private ConfigReader configReader;
  @Autowired
  private  ApplicationContext applicationContext;

  @MockBean
  private ObjectMapper objectMapper;
  @MockBean
  private TaskExecutor taskExecutor;

  @BeforeEach
  public void setUp() {
    this.secureProducerConfiguration = new BeanRegistryConfig()
        .secureProducerConfiguration(this.configReader, beanFactory, applicationContext);
  }

  @Test
  void configDisabledTest(){
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setEnabled(false);
    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);

    Assertions.assertThatNoException().isThrownBy(()->{
      this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
    });
  }

  @Test
  void configSecureWithoutProducers(){

    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setConsumerKeysEnabled(false);

    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);

    Assertions.assertThatNoException().isThrownBy(()->{
      this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
    });
  }

  @Test
  void producersNoSecure(){

    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setConsumerKeysEnabled(false);
    ProducerProperties producerProperties = new ProducerProperties();

    producerProperties.setClientId("clientId");
    producerProperties.setKeyClass(String.class);
    producerProperties.setValueClass(String.class);
    producerProperties.setTopic("TP-FAKE");
    producerProperties.setSecurityProtocol(KafkaConstants.SECURITY_PROTOCOL_CONFIG_SSL);

    producerProperties.setSslTruststoreLocation("E:/kafka351/JKS/kafka.client.truststore.jks");
    producerProperties.setSslTruststorePassword("123456");
    producerProperties.setSslKeystoreLocation("E:/kafka351/JKS/kafka.client.keystore.jks");
    producerProperties.setSslKeystorePassword("123456");
    producerProperties.setSslKeyPassword("123456");



    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);
    Mockito.when(this.configReader.getProducers()).thenReturn(Set.of("cipher-ssl"));
    Mockito.when(this.configReader.getBeanConfig("cipher-ssl")).thenReturn(producerProperties);
    Mockito.when(this.configReader.getCircuitBreakerConfig()).thenReturn(new CircuitBreakerConfig());

    try(MockedConstruction<KafkaProducer> kafkaProducer = Mockito.mockConstruction(KafkaProducer.class)){
      this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }

  }

  @Test
  void producersNoSecureSasl(){

    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setConsumerKeysEnabled(false);
    ProducerProperties producerProperties = new ProducerProperties();

    producerProperties.setClientId("clientId");

    producerProperties.setKeyClass(String.class);
    producerProperties.setValueClass(String.class);
    producerProperties.setTopic("TP-FAKE");
    producerProperties.setSecurityProtocol(KafkaConstants.SECURITY_PROTOCOL_CONFIG_SASL);

    producerProperties.setSaslMechanism("E:/kafka351/JKS/kafka.client.truststore.jks");
    producerProperties.setSaslJaasConfig("123456");
    producerProperties.setSaslClientCallbackHandlerClass(String.class);

    globalProperties.setProducerProperties(producerProperties);
    CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();

    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);
    Mockito.when(this.configReader.getProducers()).thenReturn(Set.of("cipher-sasl"));
    Mockito.when(this.configReader.getBeanConfig("cipher-sasl")).thenReturn(producerProperties);
    Mockito.when(this.configReader.getCircuitBreakerConfig()).thenReturn(circuitBreakerConfig);
    globalProperties.setProducerProperties(producerProperties);

    try(MockedConstruction<KafkaProducer> kafkaProducer = Mockito.mockConstruction(KafkaProducer.class)){
      this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }

  }

  @Test
  void secureTest(){
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setEnabled(true);
    globalProperties.setStreamKeyUpdaterProperties(new ConsumerProperties());
    globalProperties.getStreamKeyUpdaterProperties().setBootstrapServers(List.of("localhost:9092"));
    globalProperties.setApplicationId("task-key-consumer");
    globalProperties.getStreamKeyUpdaterProperties().setGroupId("grupoTest");
    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);

    try(MockedConstruction<KeyTaskConfigSync> keyTaskConfig = Mockito.mockConstruction(KeyTaskConfigSync.class,
        (mock, context)->{
          Mockito.doNothing().when(mock).start();
          Mockito.when(mock.isSuccess()).thenReturn(true);
        });
        MockedConstruction<TaskKeyUpdater> taskKeyUpdater = Mockito.mockConstruction(TaskKeyUpdater.class);
        MockedConstruction<Thread> thread = Mockito.mockConstruction(Thread.class);
    ){
      this.secureProducerConfiguration = new BeanRegistryConfig()
        .secureProducerConfiguration(this.configReader, beanFactory,applicationContext);
      this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }
  }

  @Test
  void secureNotEnoughPartitionsTest(){
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setEnabled(true);
    globalProperties.setConsumerKeysEnabled(true);
    globalProperties.setStreamKeyUpdaterProperties(new ConsumerProperties());
    globalProperties.getStreamKeyUpdaterProperties().setBootstrapServers(List.of("localhost:9092"));
    globalProperties.setApplicationId("task-key-consumer");
    globalProperties.getStreamKeyUpdaterProperties().setGroupId("grupoTest");
    globalProperties.setWaitKeyUpdater(true);
    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);

    try(MockedConstruction<KeyTaskConfigSync> keyTaskConfig = Mockito.mockConstruction(KeyTaskConfigSync.class,
        (mock, context)->{
          Mockito.doNothing().when(mock).start();
          Mockito.when(mock.isSuccess()).thenReturn(false);
        });
        MockedConstruction<TaskKeyUpdater> taskKeyUpdater = Mockito.mockConstruction(TaskKeyUpdater.class);
        MockedConstruction<Thread> thread = Mockito.mockConstruction(Thread.class);
    ){
      this.secureProducerConfiguration = new BeanRegistryConfig()
        .secureProducerConfiguration(this.configReader, beanFactory,applicationContext);
      Assertions.assertThatExceptionOfType(SecureProducerConfigException.class).isThrownBy(()->{
        this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
      });

    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }
  }

  @Test
  void secureNotEnoughPartitionsNoWaitTest(){
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setEnabled(true);
    globalProperties.setStreamKeyUpdaterProperties(new ConsumerProperties());
    globalProperties.getStreamKeyUpdaterProperties().setBootstrapServers(List.of("localhost:9092"));
    globalProperties.setApplicationId("task-key-consumer");
    globalProperties.getStreamKeyUpdaterProperties().setGroupId("grupoTest");
    globalProperties.setWaitKeyUpdater(false);
    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);

    try(MockedConstruction<KeyTaskConfigSync> keyTaskConfig = Mockito.mockConstruction(KeyTaskConfigSync.class,
        (mock, context)->{
          Mockito.doNothing().when(mock).start();
          Mockito.when(mock.isSuccess()).thenReturn(false);
        });
        MockedConstruction<TaskKeyUpdater> taskKeyUpdater = Mockito.mockConstruction(TaskKeyUpdater.class);
        MockedConstruction<Thread> thread = Mockito.mockConstruction(Thread.class);
    ){
      this.secureProducerConfiguration = new BeanRegistryConfig()
        .secureProducerConfiguration(this.configReader, beanFactory,applicationContext);
      Assertions.assertThatNoException().isThrownBy(()->{
        this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
      });

    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }
  }

  @Test
  void stopKeyUpdaterTest(){
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setEnabled(true);
    globalProperties.setStreamKeyUpdaterProperties(new ConsumerProperties());
    globalProperties.getStreamKeyUpdaterProperties().setBootstrapServers(List.of("localhost:9092"));
    globalProperties.setApplicationId("task-key-consumer");
    globalProperties.getStreamKeyUpdaterProperties().setGroupId("grupoTest");
    Mockito.when(this.configReader.getGlobalConfig()).thenReturn(globalProperties);

    try(MockedConstruction<KeyTaskConfigSync> keyTaskConfig = Mockito.mockConstruction(KeyTaskConfigSync.class,
            (mock, context)->{
              Mockito.doNothing().when(mock).start();
              Mockito.when(mock.isSuccess()).thenReturn(true);
            });
        MockedConstruction<TaskKeyUpdater> taskKeyUpdater = Mockito.mockConstruction(TaskKeyUpdater.class);
        MockedConstruction<Thread> thread = Mockito.mockConstruction(Thread.class);
    ){
      this.secureProducerConfiguration = new BeanRegistryConfig()
              .secureProducerConfiguration(this.configReader, beanFactory,applicationContext);
      this.secureProducerConfiguration.postProcessBeanDefinitionRegistry();
    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }
  }

  private void setStaticField(String fieldName, Object value) throws Exception {
    Field field = SecureProducerConfiguration.class.getDeclaredField(fieldName);
    field.setAccessible(true);
    field.set(null, value);
  }

  @Test
  void testStopKeyUpdater_WhenThreadIsNull_ShouldReturn() {
    Assertions.assertThatNoException().isThrownBy(SecureProducerConfiguration::stopKeyUpdater);
  }

  @Test
  void testStopKeyUpdater_WhenThreadIsInterrupted() throws Exception {
    Thread mockThread = Mockito.mock(Thread.class);
    Mockito.when(mockThread.isInterrupted()).thenReturn(true);

    setStaticField("keyUpdaterThread", mockThread);

    Assertions.assertThatNoException().isThrownBy(SecureProducerConfiguration::stopKeyUpdater);
  }

  @Test
  void testStopKeyUpdater_WhenThreadJoinsSuccessfully() throws Exception {
    Thread mockThread = Mockito.mock(Thread.class);
    TaskKeyUpdater mockTaskKeyUpdater = Mockito.mock(TaskKeyUpdater.class);

    setStaticField("keyUpdaterThread", mockThread);
    setStaticField("taskKeyUpdater", mockTaskKeyUpdater);

    Assertions.assertThatNoException().isThrownBy(SecureProducerConfiguration::stopKeyUpdater);

    Mockito.verify(mockTaskKeyUpdater).stop();
    Mockito.verify(mockThread).join();
  }

}

