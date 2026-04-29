package com.gs.ftt.producer.configuration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.producer.interceptors.CipherInterceptors;
import com.gs.ftt.producer.interceptors.TransactionInterceptor;
import com.gs.ftt.producer.models.GlobalProducerProperties;
import com.gs.ftt.producer.models.ProducerProperties;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.util.ConfigInheritenceTool;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.description.modifier.Visibility;
import net.bytebuddy.dynamic.scaffold.subclass.ConstructorStrategy;
import net.bytebuddy.implementation.MethodCall;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class ConfigReader {

  private static final Pattern TOPIC_PATTERN = Pattern.compile("^TP-([\\w-]+)-([\\w]+)$", Pattern.CASE_INSENSITIVE);
  private static final Set<String> VALID_ACTIONS = Set.of(ConfigReaderConstants.ADD, ConfigReaderConstants.UPDATE,
      ConfigReaderConstants.REMOVE, ConfigReaderConstants.READ);
  private final ObjectMapper objectMapper;
  private final Environment environment;
  private final Map<String, Map<String, Object>> properties;
  private final Map<String, Object> globalPropertiesMap;
  private GlobalProducerProperties globalProperties;
  private ConsumerProperties streamProperties;
  private ProducerProperties defaultProducerProperties;


  @Getter
  private CircuitBreakerConfig circuitBreakerConfig;

  private final SourcesUtil sourcesUtil;
  /**
   * Constructor also triggers configuration reading
   * @param environment
   * @param objectMapper
   */
  public ConfigReader(Environment environment, ObjectMapper objectMapper, SourcesUtil sourcesUtil) {
    this.environment = environment;
    this.properties = new HashMap<>();
    this.objectMapper = objectMapper;
    this.globalPropertiesMap = new HashMap<>();
    this.sourcesUtil = sourcesUtil;
    this.loadConfig();
  }

  /**
   * Parses application properties from spring environment
   */
  void loadConfig() {
    if (!(environment instanceof ConfigurableEnvironment)) {
      return;
    }
    this.sourcesUtil.loadConfig(KafkaConstants.PRODUCER_GLOBAL_CONFIG_PREFIX, this.globalPropertiesMap);
    this.sourcesUtil.loadGroupConfig(KafkaConstants.SECURE_PRODUCER_CONFIG_PREFIX, this.properties);

    try {
      this.globalProperties = this.objectMapper.convertValue(this.globalPropertiesMap, GlobalProducerProperties.class);
      this.streamProperties = this.objectMapper.convertValue(this.globalPropertiesMap, ConsumerProperties.class);
      this.defaultProducerProperties = this.objectMapper.convertValue(this.globalPropertiesMap, ProducerProperties.class);

      this.globalProperties.setProducerProperties(this.defaultProducerProperties);
      this.globalProperties.setStreamKeyUpdaterProperties(this.streamProperties);


      this.circuitBreakerConfig = this.objectMapper.convertValue(this.globalPropertiesMap, CircuitBreakerConfig.class);

      ConfigReader.validateGlobalConfig(this.globalProperties);
    }
    catch (IllegalArgumentException exception) {
      log.info("Inconvenient reading config... {}", String.valueOf(exception));
      Throwable cause = exception.getCause();
      if (cause != null) {
        throw new SecureProducerConfigException(cause.getMessage());
      }
      throw new SecureProducerConfigException("invalid config");
    }
    try {
      log.debug(objectMapper.writeValueAsString(this.globalProperties));
    }
    catch (JsonProcessingException exception) {
      log.debug(String.valueOf(exception));
    }

  }


  private static void validateGlobalConfig(GlobalProducerProperties globalConfig) {
    if (globalConfig.getApplicationId() == null) {
      globalConfig.setApplicationId(ConfigReaderConstants.UNNAMED_SECURE_CONSUMER + UUID.randomUUID());
      log.info("You didn't set application id... setting default value as {}", globalConfig.getApplicationId());
    }
    if (globalConfig.getStreamKeyUpdaterProperties().getBootstrapServers() == null &&
        globalConfig.getProducerProperties().getBootstrapServers() == null) {
      log.info("You didn't set bootstrap servers... setting default value as {}",
          KafkaConstants.BOOTSTRAP_SERVERS_CONFIG);
    }
  }

  public ProducerProperties getBeanConfig(String producerName) {
    Map<String, Object> config = this.properties.get(producerName);
    if (config == null) {
      throw new SecureProducerConfigException("There is no producer with name " + producerName);
    }

    this.inheritConfig(config, globalProperties.getProducerProperties());

    if (Boolean.parseBoolean((String) config.getOrDefault("secure", "false"))) {
      this.globalProperties.setConsumerKeysEnabled(true);
      ConfigReader.addSecureInterceptor(config);
    }

    this.overWriteClientId(config, producerName);

    ProducerProperties beanConfig = this.objectMapper.convertValue(config, ProducerProperties.class);

    if (this.globalProperties.isTopicValidationEnabled() && !ConfigReader.parseTopic(beanConfig.getTopic(), beanConfig)) {
      SecureProducerConfiguration.stopKeyUpdater();
      throw new SecureProducerConfigException("The topic " + beanConfig.getTopic() + " has an invalid format");
    }

    try {
      Class<? extends ProducerInterceptor<?, ?>> transactionInterceptor = new ByteBuddy()
          .subclass(TransactionInterceptor.class, ConstructorStrategy.Default.NO_CONSTRUCTORS)
          .defineConstructor(Visibility.PUBLIC)
          .intercept(
              MethodCall.invoke(TransactionInterceptor.class.getConstructor(ProducerProperties.class))
                  .with(beanConfig)
          )
          .make()
          .load(Thread.currentThread().getContextClassLoader())
          .getLoaded();

      beanConfig.addInterceptor(0, transactionInterceptor);
    }
    catch (NoSuchMethodException e) {
      log.info("Inconvenient {}", String.valueOf(e));
      throw new SecureProducerConfigException("There is no transaction interceptor defined");
    }


    try {
      log.debug("bean: {} config: {}", producerName,
          StringEscapeUtils.escapeJava(
              this.objectMapper.writeValueAsString(beanConfig)
          )
      );
    }
    catch (JsonProcessingException exception) {
      log.debug(String.valueOf(exception));
    }
    return beanConfig;
  }

  public static boolean parseTopic(String topic, ProducerProperties producerProperties) {
    Matcher matcher = TOPIC_PATTERN.matcher(topic);
    if (!matcher.find() || matcher.groupCount() != ConfigReaderConstants.GROUP_COUNT) {
      return false;
    }
    return setTopicInfo(matcher.group(ConfigReaderConstants.NAME_GROUP),
        matcher.group(ConfigReaderConstants.ACTION_GROUP), producerProperties);
  }

  public static boolean setTopicInfo(String name, String action, ProducerProperties producerProperties) {
    if (!VALID_ACTIONS.contains(action)) {
      return false;
    }
    producerProperties.setName(name);
    producerProperties.setAction(action);
    return true;
  }

  private void overWriteClientId(Map<String, Object> config, String beanName) {

    config.put(ConfigReaderConstants.CLIENT_ID, String
        .format("%s-%s-%s", this.globalProperties.getProducerProperties().getClientId(), beanName, this.globalProperties.getApplicationId())
    );
  }

  private void inheritConfig(Map<String, Object> producerProperties, ProducerProperties globalProducerProperties) {
    ConfigInheritenceTool.fillEmpty(globalProducerProperties, producerProperties);
  }


  public Set<String> getProducers() {
    this.properties.keySet().retainAll(this.globalProperties.getEnabledBeans());
    return this.properties.keySet();
  }

  public GlobalProducerProperties getGlobalConfig() {
    return this.globalProperties;
  }

  private static void addSecureInterceptor(Map<String, Object> config) {
    Object interceptors = config.getOrDefault(ConfigReaderConstants.INTERCEPTORS, "");

    String interceptorClases = null;

    if(List.class.isAssignableFrom(interceptors.getClass())) {
      interceptorClases = ((List<Class<?>>) interceptors).stream().map(Class::getName).collect(Collectors.joining(","));
    }
    else if(interceptors.getClass().equals(String.class)){
      interceptorClases = (String) interceptors;
    }
    else{
      String error = "Inconvenient interceptors are not a list or string, setting empty interceptors";
      log.info(error);
      throw new SecureProducerConfigException(error);
    }

    interceptorClases = switch ((String) config.get(ConfigReaderConstants.ALGORITHM)) {
      case KafkaConstants.AES -> CipherInterceptors.AesInterceptor.class.getName() + interceptorClases;
      case KafkaConstants.RSA -> CipherInterceptors.RsaInterceptor.class.getName() + interceptorClases;
      case KafkaConstants.FPE -> CipherInterceptors.FpeInterceptor.class.getName() + interceptorClases;
      default -> throw new SecureProducerConfigException(
          "Invalid encryption algorithm " + config.get(ConfigReaderConstants.ALGORITHM)
      );
    };

    config.put(ConfigReaderConstants.INTERCEPTORS, interceptorClases);
  }

}
