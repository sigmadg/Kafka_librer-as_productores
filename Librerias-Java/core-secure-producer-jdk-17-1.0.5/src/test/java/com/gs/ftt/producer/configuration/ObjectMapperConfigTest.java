package com.gs.ftt.producer.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;

public class ObjectMapperConfigTest {

  @Bean
  public ObjectMapper setObjectMapper() {
    return new ObjectMapper();
  }

}
