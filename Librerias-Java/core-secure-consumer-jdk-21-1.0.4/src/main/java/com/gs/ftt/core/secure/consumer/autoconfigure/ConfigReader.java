package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.core.secure.consumer.config.Consumer;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerConfigException;
import com.gs.ftt.core.secure.consumer.model.GlobalProperties;
import com.gs.ftt.core.secure.consumer.util.GeneralStringMessage;
import com.gs.ftt.core.secure.consumer.util.GeneralUtils;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.util.ConfigInheritenceTool;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.type.filter.AnnotationTypeFilter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class ConfigReader {

  private final Map<String, Object> globalPropertiesMap;
  private final Map<String, Map<String, Object>> consumersConfigMap;
  @Getter
  private final Map<String, ConsumerProperties> consumersConfig;
  private final Environment environment;
  private GlobalProperties libProperties;
  private final ClassLoader classLoader;
  private final ObjectMapper objectMapper;
  private List<String> autoconfigPackages;
  private ConsumerProperties defaultConsumerProperties;
  private final SourcesUtil sourcesUtil;

  private final static Pattern PATTER_METHOD = Pattern.compile("^(\\w{1,250}(?:\\.\\w{1,250}){0,10}\\.[A-Z]\\w{0,250})#(\\w{1,250})$");

  public ConfigReader(Environment environment,
                      ObjectMapper objectMapper, ApplicationContext applicationContext, SourcesUtil sourcesUtil) {
    this.objectMapper = objectMapper;
    this.objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
    this.environment = environment;
    this.globalPropertiesMap = new HashMap<>();
    this.consumersConfigMap = new HashMap<>();
    this.consumersConfig = new HashMap<>();

    try{
      this.autoconfigPackages = AutoConfigurationPackages.get(applicationContext.getAutowireCapableBeanFactory());
    }
    catch (IllegalStateException e) {
      log.info("Inconvinient loading autoconfiguration packages {}", e.getMessage());
      this.autoconfigPackages = new ArrayList<>();
    }

    this.classLoader = Thread.currentThread().getContextClassLoader();
    this.sourcesUtil = sourcesUtil;
    this.readConfig();
  }


  private void readConfig(){
    if (!(this.environment instanceof ConfigurableEnvironment)) {
      return;
    }
    sourcesUtil.loadConfig(KafkaConstants.CONSUMER_GLOBAL_CONFIG_PREFIX, this.globalPropertiesMap);

    sourcesUtil.loadGroupConfig(KafkaConstants.SECURE_CONSUMER_CONFIG_PREFIX, this.consumersConfigMap);


    this.libProperties = this.objectMapper.convertValue(this.globalPropertiesMap, GlobalProperties.class);
    this.defaultConsumerProperties = this.objectMapper.convertValue(this.globalPropertiesMap, ConsumerProperties.class);
    this.libProperties.setDefaultConsumerProperties(this.defaultConsumerProperties);

    this.consumersConfigMap.forEach((String key, Map<String, Object> value)->{

      this.inheritConfig(this.globalProperties().getDefaultConsumerProperties() ,value);

      ConsumerProperties consumerProps = this.objectMapper.convertValue(value, ConsumerProperties.class);
      consumerProps.setName(key);
      this.consumersConfig.put(key, consumerProps);
    });

  }

  private void inheritConfig(ConsumerProperties globalConsumerProperties, Map<String, Object> producerProperties) {
    ConfigInheritenceTool.fillEmpty(globalConsumerProperties, producerProperties);
  }

  public GlobalProperties globalProperties(){
    return this.libProperties;
  }


  public ConsumerProperties getConsumerConfig(String consumer){
    return this.consumersConfig.get(consumer);
  }

  public Class<?> loadClass(String classname) {
      try {
        return this.classLoader.loadClass(String.valueOf(classname));
      }
      catch (ClassNotFoundException e) {
        log.info("Exception loading class {}", String.valueOf(e));
        throw new SecureConsumerConfigException("Can't load class " + classname);
      }
    }

  /**
   * Load clases from autoconfigPackages property or main application package if empty
   * @return
   */
  public Set<Class<?>> loadClases(){
    if (!GeneralUtils.isNullOrEmpty(this.libProperties.getPackageEvents())) {
      this.autoconfigPackages = List.of(this.libProperties.getPackageEvents());
    }

    if (this.autoconfigPackages.isEmpty()) {
      log.info(GeneralStringMessage.PAKAGE_NOT_FOUND_LOG_MESSAGE);
    }

    log.info("Scanning packages : {}", this.autoconfigPackages);

    ClassPathScanningCandidateComponentProvider provider = new ClassPathScanningCandidateComponentProvider(false);
    provider.addIncludeFilter(new AnnotationTypeFilter(Consumer.class));

    Set<String> classNames = new HashSet<>();

    this.autoconfigPackages.forEach((String pkg) -> {
      Set<BeanDefinition> beanDefs = provider.findCandidateComponents(pkg);
      beanDefs.stream()
          .map(BeanDefinition::getBeanClassName)
          .forEach(classNames::add);
    });

    return classNames.stream().map(this::loadClass).collect(Collectors.toSet());

  }



  Map<String, ConsumerProperties> listenerFromBean(){
    return this.getConsumersConfig().entrySet().stream().filter((Map.Entry<String, ConsumerProperties> entry) -> {
      if(entry.getValue().getHandlerMethod() == null){
        return false;
      }

      Matcher matcher = ConfigReader.PATTER_METHOD.matcher(entry.getValue().getHandlerMethod());

      if(matcher.matches() && matcher.groupCount() == 2){
        entry.getValue().setHandlerClass(this.loadClass(matcher.group(1)));
        entry.getValue().setHandlerMethod(matcher.group(2));
      }
      return true;
    }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }



}
