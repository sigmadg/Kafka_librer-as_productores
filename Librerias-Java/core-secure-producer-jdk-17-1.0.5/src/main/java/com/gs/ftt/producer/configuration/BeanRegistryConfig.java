package com.gs.ftt.producer.configuration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.streaming.common.util.ClassNotFoundHandler;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

@Configuration
@PropertySource("classpath:core-secure-producer.properties")
@Slf4j
public class BeanRegistryConfig {


  @Bean("secure-producer-stop-worker-listener")
  public StopWorkerListener stopWorkerListener(@Autowired(required = false) ConfigReader configReader) {
    boolean enabled = true;
    if(configReader == null || !configReader.getGlobalConfig().isConsumerKeysEnabled()){
      enabled = false;
    }
    return new StopWorkerListener(enabled);
  }

  @ConditionalOnMissingBean(SourcesUtil.class)
  @Bean("secure-producer-source-util")
  public SourcesUtil sourcesUtil(Environment environment) {
    return new SourcesUtil(environment);
  }

  @Bean("secure-producer-config-reader")
  public ConfigReader configReader(Environment environment,
                                   SourcesUtil sourcesUtil) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      objectMapper.addHandler(new ClassNotFoundHandler());
      objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
      objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

      return new ConfigReader(environment, objectMapper, sourcesUtil);
    }
    catch (SecureProducerConfigException exception){
      log.info("Inconvenient creating reading configuration bean: {} no kafka producer will be configure",
          String.valueOf(exception));

    }
    return null;
  }


  @Bean("secure-producer-autoconfig")
  @DependsOn({"secure-producer-config-reader"})
  public SecureProducerConfiguration secureProducerConfiguration(@Autowired(required = false) ConfigReader configReader,
                                                                 BeanFactory beanFactory,
                                                                 ApplicationContext applicationContext) {

    if(configReader == null){
      return null;
    }

    try{
      SecureProducerConfiguration configuration = new SecureProducerConfiguration(configReader, applicationContext);
      configuration.setBeanFactory(beanFactory);
      return configuration;
    }
    catch (RuntimeException e){
      SecureProducerConfiguration.stopKeyUpdater();
      throw e;
    }
  }



}
