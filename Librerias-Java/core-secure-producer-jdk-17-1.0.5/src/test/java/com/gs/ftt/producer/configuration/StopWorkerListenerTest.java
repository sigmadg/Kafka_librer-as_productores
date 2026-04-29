package com.gs.ftt.producer.configuration;

import com.gs.ftt.producer.models.GlobalProducerProperties;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.event.ContextClosedEvent;

@ExtendWith(MockitoExtension.class)
public class StopWorkerListenerTest {

  private ContextClosedEvent contextClosedEvent;

  @Test
  public void test(){
    this.contextClosedEvent = Mockito.mock(ContextClosedEvent.class);
    BeanRegistryConfig beanRegistryConfig = new BeanRegistryConfig();
    ConfigReader configReader = Mockito.mock(ConfigReader.class);
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setConsumerKeysEnabled(true);
    Mockito.when(configReader.getGlobalConfig()).thenReturn(globalProperties);
    StopWorkerListener stopWorkerListener = beanRegistryConfig.stopWorkerListener(configReader);

    try(MockedStatic<SecureProducerConfiguration> secureProducerConfiguration =
            Mockito.mockStatic(SecureProducerConfiguration.class)
    ){
      stopWorkerListener.onApplicationEvent(this.contextClosedEvent);
    }

  }

  @Test
  public void taskNoConfiguredtest(){
    this.contextClosedEvent = Mockito.mock(ContextClosedEvent.class);
    BeanRegistryConfig beanRegistryConfig = new BeanRegistryConfig();
    ConfigReader configReader = Mockito.mock(ConfigReader.class);
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    globalProperties.setConsumerKeysEnabled(false);
    Mockito.when(configReader.getGlobalConfig()).thenReturn(globalProperties);
    Assertions.assertThatNoException().isThrownBy(
        ()->beanRegistryConfig.stopWorkerListener(configReader)
    );

    Assertions.assertThatNoException().isThrownBy(
        ()->beanRegistryConfig.stopWorkerListener(null)
    );
  }

}
