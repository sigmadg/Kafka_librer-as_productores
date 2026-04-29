package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.streaming.common.util.SourcesUtil;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig
@TestPropertySource(locations = {"classpath:test-listener.properties"})
public class KafkaListenersSpringTest {

  @Autowired
  private Environment environment;

  @Autowired
  private ApplicationContext applicationContext;

  @Test
  public void testListeners() {
    ConfigReader config = new ConfigReader(this.environment, new ObjectMapper(), applicationContext, new SourcesUtil(this.environment));
    KafkaListernersAutoconfigure autoconfigure = new KafkaListernersAutoconfigure(this.applicationContext, null, config);

     try (MockedConstruction<CipherManager> cm = Mockito.mockConstruction(CipherManager.class, (mock, context) -> {
     }); MockedConstruction<ConsumerWorker> cw = Mockito.mockConstruction(ConsumerWorker.class, (mock, context) -> {
     })){

       autoconfigure.generateConsumers();

     }
     catch (Exception e){

     }

  }


}
