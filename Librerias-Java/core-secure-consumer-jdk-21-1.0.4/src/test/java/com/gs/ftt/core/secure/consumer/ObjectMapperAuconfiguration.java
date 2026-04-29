package com.gs.ftt.core.secure.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObjectMapperAuconfiguration {

  @Bean
  public ObjectMapper objectMapper(){
    return new ObjectMapper();
  }

}
