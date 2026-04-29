package com.gs.ftt.streaming.common.util;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Properties;

@ExtendWith(MockitoExtension.class)
public class PropertiesUtilTest {

  @Test
  void testPutNull(){
    Properties properties = new Properties();
    String property = "empty-property";
    PropertiesUtil.putIfNotNull(properties, property, null);
    Assertions.assertThat(properties.getProperty(property)).isNull();
  }

  @Test
  void testPutValue(){
    Properties properties = new Properties();
    String property = "my-property";
    String value = "my-property-value";
    PropertiesUtil.putIfNotNull(properties, property, value);
    Assertions.assertThat(properties.getProperty(property)).isEqualTo(value);
  }

}
