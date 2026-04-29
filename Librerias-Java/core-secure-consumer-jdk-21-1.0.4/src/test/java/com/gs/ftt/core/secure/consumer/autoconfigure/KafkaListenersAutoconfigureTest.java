package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.github.benmanes.caffeine.cache.Cache;
import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerConfigException;
import com.gs.ftt.core.secure.consumer.model.CacheKey;
import com.gs.ftt.core.secure.consumer.model.GlobalProperties;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.model.TransactionAvro;
import com.gs.ftt.streaming.common.serialization.AvroDeserializer;
import com.gs.ftt.streaming.common.serialization.JsonDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.serializer.Deserializer;

import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
public class KafkaListenersAutoconfigureTest {

  @Test
  public void testKafkaListenersAutoconfigure() {
    KafkaListernersAutoconfigure autoconfigure = Mockito.mock(KafkaListernersAutoconfigure.class);
    ConfigReader configReader = Mockito.mock(ConfigReader.class);
    GlobalProperties globalProperties = Mockito.mock(GlobalProperties.class);
    Mockito.when(configReader.globalProperties()).thenReturn(globalProperties);
    Mockito.when(globalProperties.isEnableSecurityTable()).thenReturn(true).thenReturn(false);
    ContextClosedEvent contextClosedEvent = Mockito.mock(ContextClosedEvent.class);
    SecureConsumerConfig secureConsumerConfig = new SecureConsumerConfig();
    StopWorkerListener stopWorkerListener = secureConsumerConfig.stopWorkerListener(autoconfigure, configReader);
    Assertions.assertThatNoException().isThrownBy(()->{
      stopWorkerListener.onApplicationEvent(contextClosedEvent);
      stopWorkerListener.onApplicationEvent(contextClosedEvent);
    });
  }

  @Test
  public void testStopWorkers() {

    KafkaListernersAutoconfigure autoconfigure = Mockito.mock(KafkaListernersAutoconfigure.class);
    ConfigReader configReader = Mockito.mock(ConfigReader.class);
    GlobalProperties globalProperties = Mockito.mock(GlobalProperties.class);
    Mockito.when(configReader.globalProperties()).thenReturn(globalProperties);
    Mockito.when(globalProperties.isEnableSecurityTable()).thenReturn(true).thenReturn(false);
    ContextClosedEvent contextClosedEvent = Mockito.mock(ContextClosedEvent.class);
    SecureConsumerConfig secureConsumerConfig = new SecureConsumerConfig();
    StopWorkerListener stopWorkerListener = secureConsumerConfig.stopWorkerListener(autoconfigure, configReader);
    Assertions.assertThatNoException().isThrownBy(()->{
      stopWorkerListener.onApplicationEvent(contextClosedEvent);
      stopWorkerListener.onApplicationEvent(contextClosedEvent);
    });

  }

  @Test
  void testResolveSerializer_JsonDeserializer_Reflection() throws Exception {
    // Mock de ApplicationContext y dependencias
    ApplicationContext mockApplicationContext = Mockito.mock(ApplicationContext.class);
    AutowireCapableBeanFactory mockFactory = Mockito.mock(AutowireCapableBeanFactory.class);
    Mockito.when(mockApplicationContext.getAutowireCapableBeanFactory()).thenReturn(mockFactory);

    // Configuración del objeto ConsumerProperties
    ConsumerProperties consumerProperties = new ConsumerProperties();
    consumerProperties.setValueDeserializerClass((Class<? extends org.apache.kafka.common.serialization.Deserializer<?>>) (Class<?>) JsonDeserializer.class);
    consumerProperties.setValueClass(String.class);

    // Instancia de la clase a probar
    KafkaListernersAutoconfigure autoconfigure = new KafkaListernersAutoconfigure(mockApplicationContext, null, null);

    // Acceso al método privado usando reflexión
    Method resolveSerializerMethod = KafkaListernersAutoconfigure.class.getDeclaredMethod("resolveSerializer", ConsumerProperties.class);
    resolveSerializerMethod.setAccessible(true);

    // Llamada al método y validación
    Class<?> deserializerClass = (Class<?>) resolveSerializerMethod.invoke(autoconfigure, consumerProperties);

    Assertions.assertThat(deserializerClass).isNotNull();
    Assertions.assertThat(deserializerClass.getCanonicalName()).contains("JsonDeserializer");
  }

  @Test
  void testResolveSerializer_AvroDeserializer_Reflection() throws Exception {
    // Mock de ApplicationContext y dependencias
    ApplicationContext mockApplicationContext = Mockito.mock(ApplicationContext.class);
    AutowireCapableBeanFactory mockFactory = Mockito.mock(AutowireCapableBeanFactory.class);
    Mockito.when(mockApplicationContext.getAutowireCapableBeanFactory()).thenReturn(mockFactory);

    // Configuración del objeto ConsumerProperties
    ConsumerProperties consumerProperties = new ConsumerProperties();
    consumerProperties.setValueDeserializerClass((Class<? extends org.apache.kafka.common.serialization.Deserializer<?>>) (Class<?>) AvroDeserializer.class);
    consumerProperties.setValueClass(String.class);

    // Instancia de la clase a probar
    KafkaListernersAutoconfigure autoconfigure = new KafkaListernersAutoconfigure(mockApplicationContext, null, null);

    // Acceso al método privado usando reflexión
    Method resolveSerializerMethod = KafkaListernersAutoconfigure.class.getDeclaredMethod("resolveSerializer", ConsumerProperties.class);
    resolveSerializerMethod.setAccessible(true);

    // Llamada al método y validación
    Class<?> deserializerClass = (Class<?>) resolveSerializerMethod.invoke(autoconfigure, consumerProperties);

    Assertions.assertThat(deserializerClass).isNotNull();
    Assertions.assertThat(deserializerClass.getCanonicalName()).contains("AvroDeserializer");
  }

  @Test
  public void stopWorkersTest() {
    ApplicationContext applicationContext = Mockito.mock(ApplicationContext.class);
    Cache<CacheKey, AbstractCipherTool> cache = Mockito.mock(Cache.class);
    ConfigReader configReader = Mockito.mock(ConfigReader.class);

    KafkaListernersAutoconfigure autoconfigure = new KafkaListernersAutoconfigure(applicationContext, cache,
        configReader);

    autoconfigure.getRunners().put("prueba", Mockito.mock(ConsumerWorker.class));
    autoconfigure.getThreads().put("prueba", Mockito.mock(Thread.class));
    autoconfigure.setManager(Mockito.mock(CipherManager.class));
    autoconfigure.stopWorkers();
  }

  /**
   * There is no thread for a runner
   */
  @Test
  public void stopWorkersWithoutRunnterTest() {
    ApplicationContext applicationContext = Mockito.mock(ApplicationContext.class);
    Cache<CacheKey, AbstractCipherTool> cache = Mockito.mock(Cache.class);
    ConfigReader configReader = Mockito.mock(ConfigReader.class);

    KafkaListernersAutoconfigure autoconfigure = new KafkaListernersAutoconfigure(applicationContext, cache,
        configReader);

    autoconfigure.getThreads().put("prueba", Mockito.mock(Thread.class));
    autoconfigure.setManager(Mockito.mock(CipherManager.class));
    autoconfigure.stopWorkers();
  }

  /**
   * Join thread exception
   */
  @Test
  public void stopWorkersThreadJoinErrorTest() throws InterruptedException {
    ApplicationContext applicationContext = Mockito.mock(ApplicationContext.class);
    Cache<CacheKey, AbstractCipherTool> cache = Mockito.mock(Cache.class);
    ConfigReader configReader = Mockito.mock(ConfigReader.class);

    KafkaListernersAutoconfigure autoconfigure = new KafkaListernersAutoconfigure(
        applicationContext, cache, configReader);

    Thread thread = Mockito.mock(Thread.class);
    autoconfigure.getThreads().put("prueba", thread);

    autoconfigure.setManager(Mockito.mock(CipherManager.class));

    Mockito.doThrow(new InterruptedException("Error joining thread"))
        .when(thread)
        .join();


    autoconfigure.stopWorkers();
  }

  @Test
  public void resolveSerializerAvroSerializerTest() throws ClassNotFoundException {
    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
    Class<? extends Deserializer<?>> avroSerializer = (Class<? extends Deserializer<?>>)
        classLoader.loadClass("com.gs.ftt.streaming.common.serialization.AvroDeserializer");
    ConsumerProperties properties = new ConsumerProperties();
    properties.setValueClass(TransactionAvro.class);
    properties.setValueDeserializerClass((Class<? extends org.apache.kafka.common.serialization.Deserializer<?>>) avroSerializer);
    Class<? extends Deserializer<?>> prueba = (Class<? extends Deserializer<?>>)
        KafkaListernersAutoconfigure.resolveSerializer(properties);
  }

  @Test
  public void resolveSerializerAvroSerializerNullModelTest() throws ClassNotFoundException {
    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
    Class<? extends Deserializer<?>> avroSerializer = (Class<? extends Deserializer<?>>)
        classLoader.loadClass("com.gs.ftt.streaming.common.serialization.AvroDeserializer");
    ConsumerProperties properties = new ConsumerProperties();
    properties.setValueDeserializerClass((Class<? extends org.apache.kafka.common.serialization.Deserializer<?>>) avroSerializer);
    Assertions.assertThatExceptionOfType(SecureConsumerConfigException.class).isThrownBy(() -> {
      KafkaListernersAutoconfigure.resolveSerializer(properties);
    });
  }

  @Test
  public void resolveSerializerOtherSerializerTest() throws ClassNotFoundException {
    ConsumerProperties properties = new ConsumerProperties();
    properties.setValueDeserializerClass(StringDeserializer.class);
    Assertions.assertThatNoException().isThrownBy(() -> {
      KafkaListernersAutoconfigure.resolveSerializer(properties);
    });
  }



}
