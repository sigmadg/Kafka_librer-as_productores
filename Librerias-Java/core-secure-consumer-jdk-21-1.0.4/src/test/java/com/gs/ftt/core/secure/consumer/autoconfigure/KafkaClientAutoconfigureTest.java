package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.core.secure.consumer.ObjectMapperAuconfiguration;
import com.gs.ftt.core.secure.consumer.autoconfigure.mocks.FakeConsumerTest;
import com.gs.ftt.core.secure.consumer.model.CacheKey;
import com.gs.ftt.core.secure.consumer.model.GlobalProperties;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.TestPropertySource;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@SpringBootTest(classes = {ObjectMapperAuconfiguration.class})
@EnableAutoConfiguration(exclude = {SecureConsumerConfig.class})
@TestPropertySource(locations = {"classpath:test.properties"})
public class KafkaClientAutoconfigureTest {

  @Autowired
  Environment environment;

  @Autowired
  ConfigurableBeanFactory configurableBeanFactory;

  @Autowired
  ObjectMapper objectMapper;

  @Autowired
  ApplicationContext applicationContext;

  public static SecureConsumerConfig secureConsumerConfig;
  public SourcesUtil sourcesUtil;

  private KafkaListernersAutoconfigure kafkaListernersAutoconfigure;
  private Map<String, Thread> mockThreads;
  private Map<String, ConsumerWorker<?, ?>> mockRunners;
  private CipherManager mockManager;
  private ApplicationContext mockApplicationContext;
  private AutowireCapableBeanFactory mockBeanFactory;

  @BeforeEach
  public void setUp() throws Exception {
    secureConsumerConfig = new SecureConsumerConfig();
    sourcesUtil = new SourcesUtil(this.environment);

    mockApplicationContext = Mockito.mock(ApplicationContext.class);
    mockBeanFactory = Mockito.mock(AutowireCapableBeanFactory.class);

    Mockito.when(mockApplicationContext.getAutowireCapableBeanFactory()).thenReturn(mockBeanFactory);

    kafkaListernersAutoconfigure = new KafkaListernersAutoconfigure(mockApplicationContext, null, null);

    mockThreads = new HashMap<>();
    mockRunners = new HashMap<>();
    mockManager = Mockito.mock(CipherManager.class);

    setPrivateField(kafkaListernersAutoconfigure, "threads", mockThreads);
    setPrivateField(kafkaListernersAutoconfigure, "runners", mockRunners);
    setPrivateField(kafkaListernersAutoconfigure, "manager", mockManager);
  }

  private void setPrivateField(Object target, String fieldName, Object value) {
    try {
      Field field = KafkaListernersAutoconfigure.class.getDeclaredField(fieldName);
      field.setAccessible(true);
      field.set(target, value);
    } catch (Exception e) {
      throw new RuntimeException("Error modificando campo privado: " + fieldName, e);
    }
  }

  @Test
  void testStopWorkers_SuccessfulExecution() throws InterruptedException {
    String consumerName = "test-consumer";
    Thread mockThread = Mockito.mock(Thread.class);
    ConsumerWorker<?, ?> mockWorker = Mockito.mock(ConsumerWorker.class);

    mockThreads.put(consumerName, mockThread);
    mockRunners.put(consumerName, mockWorker);

    kafkaListernersAutoconfigure.stopWorkers();

    Mockito.verify(mockWorker).stop();
    Mockito.verify(mockThread).join();
    Mockito.verify(mockManager).close();
  }

  @Test
  void testStopWorkers_InterruptedException_ShouldHandleGracefully() throws InterruptedException {
    String consumerName = "test-consumer";
    Thread mockThread = Mockito.mock(Thread.class);
    ConsumerWorker<?, ?> mockWorker = Mockito.mock(ConsumerWorker.class);

    Mockito.doThrow(new InterruptedException("Thread interrupted")).when(mockThread).join();

    mockThreads.put(consumerName, mockThread);
    mockRunners.put(consumerName, mockWorker);

    Assertions.assertThatNoException().isThrownBy(() -> kafkaListernersAutoconfigure.stopWorkers());

    Mockito.verify(mockWorker).stop();
    Mockito.verify(mockThread).join();
    Mockito.verify(mockManager).close();
  }

  @Test
  void configReaderBeanTest(){
    ConfigReader configReader  = secureConsumerConfig.configReaderBean(environment, applicationContext, sourcesUtil);

    Assertions.assertThat(configReader.globalProperties().isEnabled()).isTrue();

    Assertions.assertThat(configReader.getConsumerConfig("fake-consumer").getAlgorithm()).isEqualTo("AES");

    Set<Class<?>> consumers = configReader.loadClases();

    Assertions.assertThat(consumers.contains(FakeConsumerTest.class)).isTrue();

  }

  @Test
  void cipherToolCacheBeanTest(){
    Cache<CacheKey, AbstractCipherTool> cache  = secureConsumerConfig.cipherToolCacheBean();

    Assertions.assertThat(cache).isNotNull();
  }

  @Test
  void disabledKafkaClientAutoconfigureBeanTest(){

    GlobalProperties fakeProperties = new GlobalProperties();
    fakeProperties.setEnabled(false);

    ConfigReader configReader = Mockito.mock(ConfigReader.class);
    Mockito.when(configReader.globalProperties()).thenReturn(fakeProperties);

    secureConsumerConfig.kafkaClientAutoconfigureBean(applicationContext, null,
        configReader);
  }


  @Test
  void kafkaClientAutoconfigureBean(){

    ConfigReader configReader  = secureConsumerConfig.configReaderBean(environment, applicationContext, this.sourcesUtil);
    Cache<CacheKey, AbstractCipherTool> cache  = secureConsumerConfig.cipherToolCacheBean();

    try(MockedConstruction cipherManager = Mockito.mockConstruction(CipherManager.class);
    MockedConstruction consumerWorker = Mockito.mockConstruction(ConsumerWorker.class)){
      KafkaListernersAutoconfigure clientAutoconfigureBean = secureConsumerConfig
          .kafkaClientAutoconfigureBean(applicationContext, cache, configReader);
      clientAutoconfigureBean.generateConsumers();
    }
    catch (Exception e){
      ;
    }



  }

  @Test
  void testNoArgsConstructor() {
    CacheKey cacheKey = new CacheKey();
    Assertions.assertThat(cacheKey).isNotNull();
  }

  @Test
  void testAllArgsConstructor() {
    Access access = new Access();
    CacheKey cacheKey = new CacheKey(access, "AES");

    Assertions.assertThat(cacheKey.getAccesos()).isEqualTo(access);
    Assertions.assertThat(cacheKey.getAlgoritmo()).isEqualTo("AES");
  }

  @Test
  void testEqualsAndHashCode() {
    Access access = new Access();

    CacheKey key1 = new CacheKey(access, "AES");
    CacheKey key2 = new CacheKey(access, "AES");
    CacheKey key3 = new CacheKey(null, null);

    Assertions.assertThat(key1).isEqualTo(key2);
    Assertions.assertThat(key1.hashCode()).isEqualTo(key2.hashCode());
    Assertions.assertThat(key1).isNotEqualTo(key3);
    Assertions.assertThat(key1.hashCode()).isNotEqualTo(key3.hashCode());
  }

  @Test
  void testSettersAndGetters() {
    Access access = new Access();
    CacheKey cacheKey = new CacheKey();

    cacheKey.setAccesos(access);
    cacheKey.setAlgoritmo("RSA");

    Assertions.assertThat(cacheKey.getAccesos()).isEqualTo(access);
    Assertions.assertThat(cacheKey.getAlgoritmo()).isEqualTo("RSA");
  }


}
