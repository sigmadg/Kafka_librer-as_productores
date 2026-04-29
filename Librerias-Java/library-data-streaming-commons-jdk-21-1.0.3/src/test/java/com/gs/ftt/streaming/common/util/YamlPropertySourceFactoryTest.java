package com.gs.ftt.streaming.common.util;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.support.EncodedResource;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class YamlPropertySourceFactoryTest {

  @Test
  void test(){
    YamlPropertySourceFactory factory = new YamlPropertySourceFactory();

    EncodedResource encodedResource = Mockito.mock(EncodedResource.class);
    try{
      factory.createPropertySource("prueba", encodedResource);
    }
    catch (Exception e){
      log.error(e.getMessage());
    }


  }

}
