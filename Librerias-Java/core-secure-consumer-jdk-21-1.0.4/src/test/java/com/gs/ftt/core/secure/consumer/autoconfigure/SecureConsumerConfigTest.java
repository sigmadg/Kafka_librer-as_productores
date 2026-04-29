package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.gs.ftt.core.secure.consumer.model.GlobalProperties;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.env.Environment;

@ExtendWith(MockitoExtension.class)
class SecureConsumerConfigTest {

  @MockBean
  private Environment environment;

  @Test
  public void testSourcesUtil(){
    SourcesUtil util = new SecureConsumerConfig().sourceUtil(this.environment);
    Assertions.assertNotNull(util);
  }

  @Test
  public void testStopWorkerListener(){
    StopWorkerListener util = new SecureConsumerConfig().stopWorkerListener(null, null);
    Assertions.assertNotNull(util);
    GlobalProperties globalProperties = new GlobalProperties();
    globalProperties.setEnableSecurityTable(false);
    ConfigReader configReader = Mockito.mock(ConfigReader.class);
    Mockito.when(configReader.globalProperties()).thenReturn(globalProperties);
    util = new SecureConsumerConfig().stopWorkerListener(null, configReader);
    Assertions.assertNotNull(util);
    globalProperties.setEnableSecurityTable(true);
    util = new SecureConsumerConfig().stopWorkerListener(null, configReader);
    Assertions.assertNotNull(util);
  }




}