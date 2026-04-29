package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.core.secure.consumer.model.CacheKey;
import com.gs.ftt.streaming.common.util.ClassNotFoundHandler;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;

import java.util.concurrent.TimeUnit;

@Configuration
public class SecureConsumerConfig {

  @ConditionalOnMissingBean(SourcesUtil.class)
  @Bean("secure-consumer-source-util")
  public SourcesUtil sourceUtil(Environment environment){
    return new SourcesUtil(environment);
  }

  @Bean("secure-consumer-config-reader")
  public ConfigReader configReaderBean(Environment environment, ApplicationContext applicationContext,
                                       SourcesUtil sourceUtil){
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.addHandler(new ClassNotFoundHandler());
    objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    return new ConfigReader(environment, objectMapper, applicationContext, sourceUtil);
  }

  @Bean("secure-consumer-cipher-tool-cache")
  public Cache<CacheKey, AbstractCipherTool> cipherToolCacheBean(){
    return Caffeine.newBuilder().expireAfterWrite(1, TimeUnit.DAYS).build();
  }

  @DependsOn({"secure-consumer-config-reader", "secure-consumer-cipher-tool-cache"})
  @Bean("secure-consumer-kafka-client-autoconfig")
  public KafkaListernersAutoconfigure kafkaClientAutoconfigureBean(ApplicationContext applicationContext,
                                                                   Cache<CacheKey, AbstractCipherTool> cache,
                                                                   ConfigReader configReader){
    KafkaListernersAutoconfigure listerner = new KafkaListernersAutoconfigure(applicationContext, cache, configReader);
    listerner.generateConsumers();
    return listerner;
  }

  @Bean("secure-consumer-stop-worker-listener")
  public StopWorkerListener stopWorkerListener(KafkaListernersAutoconfigure kafkaConsumers,
                                               @Autowired(required = false) ConfigReader configReader){
    if(configReader == null){
      return new StopWorkerListener(kafkaConsumers, false);
    }
    if(!configReader.globalProperties().isEnableSecurityTable()){
      return new StopWorkerListener(kafkaConsumers, false);
    }
    return new StopWorkerListener(kafkaConsumers, true);
  }

}
