package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.core.secure.consumer.model.GlobalProperties;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.mock.env.MockPropertySource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ConfigReaderTest {

  private ConfigurableEnvironment environment;

  private ApplicationContext applicationContext;

  private ObjectMapper objectMapper;

  private ConfigReader configReader;
  private SourcesUtil sourcesUtil;

  @BeforeEach
  public void setUp() {
    this.environment = Mockito.mock(ConfigurableEnvironment.class);
    this.sourcesUtil = new SourcesUtil(environment);
    this.applicationContext = Mockito.mock(ApplicationContext.class);
    this.objectMapper = Mockito.mock(ObjectMapper.class);
  }

  @Test
  void setBeanDefaultsSaslConfig() {
    Map<String, Object> value = new HashMap<>();
    GlobalProperties libProperties = new GlobalProperties();
    libProperties.setDefaultConsumerProperties(new ConsumerProperties());
    libProperties.getDefaultConsumerProperties().setSecurityProtocol("SASL_SSL");
    libProperties.getDefaultConsumerProperties().setSaslClientCallbackHandlerClass(org.apache.kafka.common.security.authenticator.SaslClientCallbackHandler.class);
    when(objectMapper.convertValue(any(Map.class), eq(GlobalProperties.class))).thenReturn(libProperties);
    MutablePropertySources propertySources = new MutablePropertySources();
    propertySources.addLast(new MockPropertySource("mockSource"));
    when(environment.getPropertySources()).thenReturn(propertySources);


    try (MockedStatic<AutoConfigurationPackages> mockedPackages = mockStatic(AutoConfigurationPackages.class)) {
      mockedPackages.when(() -> AutoConfigurationPackages.get(applicationContext.getAutowireCapableBeanFactory()))
          .thenReturn(List.of("com.example.package"));
      this.configReader = new ConfigReader(environment, objectMapper, applicationContext, this.sourcesUtil);
    }
  }

  @Test
  void setBeanDefaultsSslConfig() {
    Map<String, Object> value = new HashMap<>();
    GlobalProperties libProperties = new GlobalProperties();
    libProperties.setDefaultConsumerProperties(new ConsumerProperties());
    libProperties.getDefaultConsumerProperties().setSecurityProtocol("SSL");

    when(objectMapper.convertValue(any(Map.class), eq(GlobalProperties.class))).thenReturn(libProperties);
    MutablePropertySources propertySources = new MutablePropertySources();
    propertySources.addLast(new MockPropertySource("mockSource"));
    when(environment.getPropertySources()).thenReturn(propertySources);


    try (MockedStatic<AutoConfigurationPackages> mockedPackages = mockStatic(AutoConfigurationPackages.class)) {
      mockedPackages.when(() -> AutoConfigurationPackages.get(applicationContext.getAutowireCapableBeanFactory()))
          .thenReturn(List.of("com.example.package"));
      this.configReader = new ConfigReader(environment, objectMapper, applicationContext, this.sourcesUtil);
    }
  }

  @Test
  void setBeanDefaultsSaslPlainTextConfig() {
    Map<String, Object> value = new HashMap<>();
    GlobalProperties libProperties = new GlobalProperties();
    libProperties.setDefaultConsumerProperties(new ConsumerProperties());
    libProperties.getDefaultConsumerProperties().setSecurityProtocol("SASL_PLAINTEXT");
    libProperties.getDefaultConsumerProperties().setSaslClientCallbackHandlerClass(org.apache.kafka.common.security.authenticator.SaslClientCallbackHandler.class);

    when(objectMapper.convertValue(any(Map.class), eq(GlobalProperties.class))).thenReturn(libProperties);
    MutablePropertySources propertySources = new MutablePropertySources();
    propertySources.addLast(new MockPropertySource("mockSource"));
    when(environment.getPropertySources()).thenReturn(propertySources);


    try (MockedStatic<AutoConfigurationPackages> mockedPackages = mockStatic(AutoConfigurationPackages.class)) {
      mockedPackages.when(() -> AutoConfigurationPackages.get(applicationContext.getAutowireCapableBeanFactory()))
          .thenReturn(List.of("com.example.package"));
      this.configReader = new ConfigReader(environment, objectMapper, applicationContext, this.sourcesUtil );
    }
  }
}
