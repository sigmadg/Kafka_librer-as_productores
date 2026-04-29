package com.gs.ftt.streaming.common.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
public class ConfigInheritenceToolTest {

  @Test
  void testFillEmptyTotalInherit(){

    ConsumerProperties defaultProperties = new ConsumerProperties();
    Map<String, Object> myProperties = new HashMap<>();

    ConfigInheritenceTool.fillEmpty(defaultProperties, myProperties);

    ObjectMapper mapper = new ObjectMapper();
    mapper.addHandler(new ClassNotFoundHandler());
    mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    ConsumerProperties myPropertiesInherited = mapper.convertValue(myProperties, ConsumerProperties.class);

    Assertions.assertThat(myPropertiesInherited).usingRecursiveComparison().isEqualTo(defaultProperties);
  }

  @Test
  void testInheritHashMap(){
    ConsumerProperties defaultProperties = new ConsumerProperties();
    Map<String, String> customProperties = new HashMap<>();
    customProperties.put("my-key", "my-value");
    defaultProperties.setCustomProperties(customProperties);
    Map<String, Object> myProperties = new HashMap<>();

    ConfigInheritenceTool.fillEmpty(defaultProperties, myProperties);

    ObjectMapper mapper = new ObjectMapper();
    mapper.addHandler(new ClassNotFoundHandler());
    mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    ConsumerProperties myPropertiesInherited = mapper.convertValue(myProperties, ConsumerProperties.class);

    Assertions.assertThat(myPropertiesInherited.getCustomProperties())
        .usingRecursiveComparison()
        .isEqualTo(customProperties);
  }

  @Test
  void testFillEmptyTotalConfigNotReplace(){

    ConsumerProperties defaultProperties = new ConsumerProperties();
    Map<String, Object> myProperties = new HashMap<>();
    myProperties.put("avro", true);

    ConfigInheritenceTool.fillEmpty(defaultProperties, myProperties);

    ObjectMapper mapper = new ObjectMapper();
    mapper.addHandler(new ClassNotFoundHandler());
    mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    ConsumerProperties myPropertiesInherited = mapper.convertValue(myProperties, ConsumerProperties.class);

    Assertions.assertThat(myPropertiesInherited.isAvro()).isTrue();
  }

  @Test
  void testIsPrimitive(){
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Integer.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Long.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Double.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Float.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Boolean.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Character.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Byte.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Short.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(String.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Class.class)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(Void.TYPE)).isTrue();
    Assertions.assertThat(ConfigInheritenceTool.isPrimitive(HashMap.class)).isFalse();
  }
  @Test
  void testGetList() throws IllegalAccessException {
    Field mockField = Mockito.mock(Field.class);
    Mockito.when(mockField.get(ArgumentMatchers.any())).thenThrow(new IllegalAccessException("error") );
    ConfigInheritenceTool.getList(mockField, new Object(), "prueba");
  }



}
