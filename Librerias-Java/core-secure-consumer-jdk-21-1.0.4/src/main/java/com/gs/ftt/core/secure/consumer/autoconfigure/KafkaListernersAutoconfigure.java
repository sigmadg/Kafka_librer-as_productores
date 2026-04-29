package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.github.benmanes.caffeine.cache.Cache;
import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.core.secure.consumer.config.CustomCustomerListenerKafka;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerConfigException;
import com.gs.ftt.core.secure.consumer.model.CacheKey;
import com.gs.ftt.core.secure.consumer.util.GeneralStringMessage;
import com.gs.ftt.core.secure.consumer.util.GeneralUtils;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.serialization.AvroDeserializer;
// import com.gs.ftt.streaming.common.serialization.AvroDeserializerV2; // No disponible en library-data-streaming-commons:1.0.4
import com.gs.ftt.streaming.common.serialization.JsonDeserializer;
import com.gs.ftt.streaming.common.util.ErrorConsumerHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.description.modifier.Visibility;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.dynamic.scaffold.subclass.ConstructorStrategy;
import net.bytebuddy.implementation.MethodCall;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.Deserializer;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

@Slf4j
public class KafkaListernersAutoconfigure {

  @Getter(AccessLevel.PACKAGE)
  private final Map<String, Thread> threads;
  @Getter(AccessLevel.PACKAGE)
  private final Map<String, ConsumerWorker<?, ?>> runners;

  private final AutowireCapableBeanFactory factory;

  @Setter(AccessLevel.PACKAGE)
  @Getter(AccessLevel.PACKAGE)
  private CipherManager manager;

  private final Map<Class<?>, Object> instances;

  private final ConfigReader configReader;

  private final Cache<CacheKey, AbstractCipherTool> keysCache;

  public KafkaListernersAutoconfigure(ApplicationContext applicationContext,
                                      Cache<CacheKey, AbstractCipherTool> cache, ConfigReader configReader) {
    this.keysCache = cache;
    this.configReader = configReader;
    this.factory = applicationContext.getAutowireCapableBeanFactory();
    this.threads = new HashMap<>();
    this.runners = new HashMap<>();
    this.instances = new HashMap<>();
  }


  public void generateConsumers() {
    if (!this.configReader.globalProperties().isEnabled()) {
      return;
    }

    Set<Class<?>> classes = this.configReader.loadClases();

    for (Class<?> clase : classes) {
      Object consumerInstance = this.factory.createBean(clase);
      this.instances.put(clase, consumerInstance);
      try {
        this.listenerFromMethod(clase, consumerInstance);
      } catch (RuntimeException e) {
        log.info(GeneralStringMessage.GENERAL_EXCEPTION_MESSAGE, e.getMessage());
        throw e;
      }
    }

    // Loading properties declared listeners

    this.configReader.listenerFromBean().forEach((String name, ConsumerProperties properties) -> {
      Object instance = this.instances.getOrDefault(properties.getHandlerClass(),
              this.factory.createBean(properties.getHandlerClass()));

      try {
        Method method = properties.getHandlerClass().getDeclaredMethod(properties.getHandlerMethod(),
                List.class);

        this.runConsumer(instance, method, properties, name);

      } catch (NoSuchMethodException e) {
        throw new RuntimeException(e);
      }
    });


    if (this.configReader.globalProperties().isEnableSecurityTable()) {
      this.manager = new CipherManager(this.keysCache, this.configReader.globalProperties());
      this.manager.startKeysTable();
    }

  }

  void listenerFromMethod(Class<?> clase, Object consumerInstance) {
    final Method[] methods = clase.getMethods();
    log.info(GeneralStringMessage.START_METHOD_SCANNER_MESSAGE);
    int countMethod = 0;
    for (final Method method : methods) {
      CustomCustomerListenerKafka kafkaImplements = GeneralUtils.getConsumerMetadata(method);

      if (kafkaImplements == null) {
        continue;
      }
      countMethod++;
      if (method.getReturnType() != Boolean.class) {
        throw new SecureConsumerConfigException("Return type must be boolean for consumer, inconvenient at " +
                clase.getName() + "#" + method.getName());
      }

      String name = kafkaImplements.name();

      ConsumerProperties consumerProps = this.configReader.getConsumerConfig(name);

      if (consumerProps == null) {
        throw new SecureConsumerConfigException("No consumer config found for bean name " + name);
      }

      this.runConsumer(consumerInstance, method, consumerProps, name);

    }
    log.info(GeneralStringMessage.END_METHOD_SCANNER_MESSAGE, countMethod);
  }


  static Class<? extends Deserializer<?>> resolveSerializer(ConsumerProperties properties) {
    Class<? extends Deserializer<?>> originalDeserializer = properties.getValueDeserializerClass();

    if (originalDeserializer.getCanonicalName().equals(JsonDeserializer.class.getCanonicalName())
            || originalDeserializer.getCanonicalName().equals(AvroDeserializer.class.getCanonicalName())) {

      Class<?> modelClass = properties.getValueClass();
      try {
        if (modelClass == null) {
          throw new SecureConsumerConfigException("Model class must be defined for deserializer " + originalDeserializer.getName());
        }

        TypeDescription.Generic type = TypeDescription.Generic.Builder.parameterizedType(originalDeserializer, modelClass)
                .build();

        return (Class<? extends Deserializer<?>>) new ByteBuddy()
                .subclass(type, ConstructorStrategy.Default.NO_CONSTRUCTORS)
                .defineConstructor(Visibility.PUBLIC)
                .intercept(
                        MethodCall.invoke(originalDeserializer.getConstructor(Class.class))
                                .with(modelClass)
                )
                .make()
                .load(Thread.currentThread().getContextClassLoader())
                .getLoaded();
      } catch (NoSuchMethodException e) {
        throw new SecureConsumerConfigException("deserializer class creation inconvenient " + e.getMessage());
      }
    }
    // AvroDeserializerV2 no está disponible en library-data-streaming-commons:1.0.4
    // Comentado temporalmente hasta que esté disponible
    // Si se necesita AvroDeserializerV2, usar AvroDeserializer en su lugar
    /*
    else if (originalDeserializer.getCanonicalName().equals("com.gs.ftt.streaming.common.serialization.AvroDeserializerV2")) {
      Class<?> modelClass = properties.getValueClass();
      String previousSchema = properties.getPreviousSchema();
      if (modelClass == null) {
        throw new SecureConsumerConfigException("Model class must be defined for deserializer " + originalDeserializer.getName());
      }

      try {
        TypeDescription.Generic type = TypeDescription.Generic.Builder.parameterizedType(originalDeserializer, modelClass)
                .build();

        return (Class<? extends Deserializer<?>>) new ByteBuddy()
                .subclass(type, ConstructorStrategy.Default.NO_CONSTRUCTORS)
                .defineConstructor(Visibility.PUBLIC)
                .intercept(
                        MethodCall.invoke(originalDeserializer.getConstructor(String.class, Class.class))
                                .with(previousSchema, modelClass)
                )
                .make()
                .load(Thread.currentThread().getContextClassLoader())
                .getLoaded();
      } catch (NoSuchMethodException e) {
        throw new SecureConsumerConfigException("deserializer class creation inconvenient " + e.getMessage());
      }
    }
    */
    return originalDeserializer;
  }

  private void runConsumer(Object consumerInstance, Method method, ConsumerProperties consumerProps, String beanName) {
    // Mapea configuración del properties
    consumerProps.setEnableAutoCommit(false);

    if (consumerProps.getSecure()) {
      this.configReader.globalProperties().setEnableSecurityTable(true);
    }

    consumerProps.setValueDeserializerClass(KafkaListernersAutoconfigure.resolveSerializer(consumerProps));

    Class<? extends ErrorConsumerHandler<?, ?>> errorHandlerClass = consumerProps.getErrorHandlerClass();
    ErrorConsumerHandler<?, ?> errorHandler = null;

    if (errorHandlerClass != null) {
      errorHandler = this.factory.createBean(errorHandlerClass);
    }

    Integer workers = consumerProps.getWorkers();
    for (int i = 1; i <= workers; i++) {

      String applicationId = this.configReader.globalProperties().getApplicationId();

      String threadName = String.format("%s-%s", beanName, i);

      Properties consumerPorperties = consumerProps.getProperties(applicationId, threadName);
      Deserializer<?> keyDeserializer = this.factory.createBean(consumerProps.getKeyDeserializerClass());
      Deserializer<?> valueDeserializer = this.factory.createBean(consumerProps.getValueDeserializerClass());

      ConsumerWorker<?, ?> worker = ConsumerWorker.builder()
              .method(method)
              .running(true)
              .consumerInstance(consumerInstance)
              .pollDurationTime(consumerProps.getPollDurationTime())
              .retries(consumerProps.getRetries())
              .topic(consumerProps.getTopic())
              .algorithm(consumerProps.getAlgorithm())
              .manager(this.manager)
              .offsets(new HashMap<>())
              .secure(consumerProps.getSecure())
              .kafkaConsumer(new KafkaConsumer(consumerPorperties, keyDeserializer, valueDeserializer))
              .keyDeserializer(keyDeserializer)
              .valueDeserializer(valueDeserializer)
              .errorHandler(errorHandler)
              .build();

      runners.put(consumerProps.getName(), worker);

      Thread thread = new Thread(worker);
      thread.setName(threadName);
      this.threads.put(threadName, thread);
      thread.start();
    }


  }


  public void stopWorkers() {
    this.threads.forEach((String name, Thread thread) -> {
      try {
        Optional<ConsumerWorker<?, ?>> optional = Optional.ofNullable(this.runners.get(name));
        optional.ifPresent(ConsumerWorker::stop);
        thread.join();
      } catch (InterruptedException e) {
        log.info("Inconvenient joining threads {}", String.valueOf(e));
        Thread.currentThread().interrupt();
      }
    });

    this.manager.close();
  }

}
