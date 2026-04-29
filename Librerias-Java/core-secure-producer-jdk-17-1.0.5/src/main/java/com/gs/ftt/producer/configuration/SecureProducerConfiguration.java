package com.gs.ftt.producer.configuration;

import com.gs.ftt.producer.ProducerWrapper;
import com.gs.ftt.producer.RetransmissionWrapper;
import com.gs.ftt.producer.SecureProducer;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.producer.exception.SecureProducerException;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.GlobalProducerProperties;
import com.gs.ftt.producer.models.ProducerProperties;
import com.gs.ftt.producer.models.SuccessHandler;
import com.gs.ftt.producer.serialization.AccesoDeserializer;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.util.ErrorUtil;
import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.description.modifier.Visibility;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.dynamic.scaffold.subclass.ConstructorStrategy;
import net.bytebuddy.implementation.MethodCall;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;

import javax.annotation.PostConstruct;
import javax.annotation.Priority;
import java.lang.reflect.InvocationTargetException;
import java.util.Properties;

@Slf4j
@Primary
@Priority(Ordered.LOWEST_PRECEDENCE)
@Configuration
public class SecureProducerConfiguration implements BeanFactoryAware {

  private static Thread keyUpdaterThread;
  private static TaskKeyUpdater taskKeyUpdater;
  private KeyTaskConfigSync keyTaskConfigSync;
  private BeanFactory beanFactory;
  private final ConfigReader configReader;

  private final AutowireCapableBeanFactory factory;

  public SecureProducerConfiguration(ConfigReader configReader, ApplicationContext applicationContext) {
    this.keyTaskConfigSync = new KeyTaskConfigSync();
    this.configReader = configReader;
    this.factory = applicationContext.getAutowireCapableBeanFactory();
  }

  @PostConstruct
  public void postProcessBeanDefinitionRegistry() {
    if (!this.configReader.getGlobalConfig().isEnabled()){
      return;
    }

    for (String beanName : this.configReader.getProducers()){
      try{
        this.registerBean(beanName);
      }
      catch (SecureProducerConfigException exception){
        log.info("Inconvenient configuring secure producer bean {}, details: {}", beanName, exception.getMessage());
      }
    }

    if(this.configReader.getGlobalConfig().isConsumerKeysEnabled()){
      try {
        SecureProducerConfiguration.startTasksKeyUpdating(this.configReader.getGlobalConfig(),
            this.keyTaskConfigSync);
      }
      catch (SecureProducerConfigException exception){
        log.info("Cannot start key consumer task {}", exception.getMessage());
        if(this.configReader.getGlobalConfig().isWaitKeyUpdater()){
          throw exception;
        }
      }
    }


  }


  private void registerBean(String bean){

    ProducerProperties propiedadesKafka = this.configReader.getBeanConfig(bean);

    Serializer<?> keySerializer = this.factory.createBean(propiedadesKafka.getKeySerializerClass());

    Serializer<?> valueSerializer = this.factory.createBean(propiedadesKafka.getValueSerializerClass());

    KafkaProducer<?, ?> producer;
    try{
      producer = new KafkaProducer<>(propiedadesKafka.getPropertiesProducer(), keySerializer, valueSerializer);
    }
    catch (KafkaException exception){
      String detail = ErrorUtil.getCause(exception);
      log.info("Inconvenient creating bean {}: {} - {}", bean, String.valueOf(exception), detail);
      Throwable cause = exception.getCause();
      if (cause != null){
        throw new SecureProducerConfigException(cause.getMessage());
      }
      throw new SecureProducerConfigException(exception.getMessage());
    }


    Class<?> keyClass = propiedadesKafka.getKeyClass();
    Class<?> valueClass = propiedadesKafka.getValueClass();

    Class<? extends ErrorHandler<?>> errorHandlerClass = propiedadesKafka.getErrorHandlerClass();
    Class<? extends SuccessHandler<?, ?>> successHandlerClass = propiedadesKafka.getSuccessHandlerClass();

    ErrorHandler<?> errorHandler = null;
    SuccessHandler<?, ?> successHandler = null;

    if(errorHandlerClass != null){
      errorHandler = this.factory.createBean(errorHandlerClass);
    }

    if(successHandlerClass != null){
      successHandler = this.factory.createBean(successHandlerClass);
    }

    ProducerCircuitBreaker circuitBreaker = new ProducerCircuitBreaker(this.configReader.getCircuitBreakerConfig());

    Class<?> wrapperImplementation = ProducerWrapper.class;
    if(propiedadesKafka.getRetransmission()){
      wrapperImplementation = RetransmissionWrapper.class;
    }

    try {
      Class<?> constructor = new ByteBuddy()
          .subclass(TypeDescription.Generic.Builder.parameterizedType(
                  wrapperImplementation, keyClass, valueClass).build(),
              ConstructorStrategy.Default.NO_CONSTRUCTORS
          )
          .defineConstructor(Visibility.PUBLIC)
          .intercept(
              MethodCall.invoke(wrapperImplementation.getConstructor(KafkaProducer.class, String.class,
                      SuccessHandler.class, ErrorHandler.class, ProducerCircuitBreaker.class, Boolean.class))
                  .with(producer, propiedadesKafka.getTopic(), successHandler, errorHandler, circuitBreaker,
                      propiedadesKafka.getImmutable())
          )
          .make()
          .load(Thread.currentThread().getContextClassLoader())
          .getLoaded();

      SecureProducer<?, ?> secureProducer = (SecureProducer<?, ?>) constructor.getConstructor().newInstance();

      DefaultListableBeanFactory defaultListableBeanFactory = (DefaultListableBeanFactory) this.beanFactory;

      GenericBeanDefinition beanDefinition = new GenericBeanDefinition();
      beanDefinition.setBeanClass(SecureProducer.class);
      beanDefinition.setInstanceSupplier(() -> secureProducer);

      defaultListableBeanFactory.registerBeanDefinition(bean, beanDefinition);

    }
    catch (NoSuchMethodException| InvocationTargetException| InstantiationException| IllegalAccessException e) {
      log.info("Inconvenient encounter on secure producer registration {}", e);
      throw new SecureProducerConfigException(
          String.format("Inconvenient loading classes %s %s", keyClass.getCanonicalName(),
              valueClass.getCanonicalName()));
    }
  }


  public static void stopKeyUpdater(){
    if(SecureProducerConfiguration.keyUpdaterThread == null){
      return;
    }
    if(SecureProducerConfiguration.keyUpdaterThread.isInterrupted()){
      return;
    }
    try {
      SecureProducerConfiguration.taskKeyUpdater.stop();

      SecureProducerConfiguration.keyUpdaterThread.join();
    }
    catch (InterruptedException e) {
      log.info("key updater thread joining inconvenient {}", e);
      Thread.currentThread().interrupt();
      throw new SecureProducerException("Inconvenient joining key updater thread");
    }

  }

  @Override
  public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
    this.beanFactory = beanFactory;
  }

  private static void startTasksKeyUpdating(GlobalProducerProperties globalConfig, KeyTaskConfigSync keyTaskConfigSync){

    Properties keyConsumerProperties = globalConfig.getStreamKeyUpdaterProperties()
        .getProperties(globalConfig.getApplicationId(), null);
    keyConsumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
    keyConsumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, AccesoDeserializer.class);
    keyConsumerProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
    keyConsumerProperties.put(ConsumerConfig.PARTITION_ASSIGNMENT_STRATEGY_CONFIG, KafkaConstants.STICKY_ASSIGNOR);
    keyConsumerProperties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "1");

    SecureProducerConfiguration.taskKeyUpdater = new TaskKeyUpdater(
        keyConsumerProperties, globalConfig, keyTaskConfigSync
    );

    SecureProducerConfiguration.keyUpdaterThread = new Thread(SecureProducerConfiguration.taskKeyUpdater);

    try{
      SecureProducerConfiguration.keyUpdaterThread.start();
    }
    catch (RuntimeException exception){
      log.info("Inconvenient starting key update task {}", String.valueOf(exception));
      Thread.currentThread().interrupt();
      throw new SecureProducerConfigException("Inconvenient starting consumer keys task");
    }

    if(!globalConfig.isWaitKeyUpdater()){
      return;
    }

    try {
      keyTaskConfigSync.start();
    }
    catch (InterruptedException exception) {
      log.info("Inconvenient locking thread for waiting key update task {}", String.valueOf(exception));
      Thread.currentThread().interrupt();
      throw new SecureProducerConfigException("Inconvenient locking initialization for consumer keys task");
    }

    if(!keyTaskConfigSync.isSuccess()){
      log.info("Exiting due to not tasks for keys updating running");
      throw new SecureProducerConfigException("Inconvenient starting consumer keys task");
    }
  }


}
