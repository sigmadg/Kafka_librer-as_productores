package com.gs.ftt.streaming.common.serialization;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@Slf4j
public class JsonDeserializer<T> implements Deserializer<T> {


  protected final Class<T> targetType;

  private final ObjectMapper objectMapper;

  private Charset encoding = StandardCharsets.UTF_8;

  public JsonDeserializer(Class<T> targetType) {
    this.targetType = targetType;
    this.objectMapper = new ObjectMapper();
  }

  @Override
  public T deserialize(String s, byte[] bytes) {
    try {
      String json = new String(bytes, this.encoding);

      return this.objectMapper.readValue(json, this.targetType);

    }
    catch (JsonProcessingException e) {
      log.info("Inconvenient deserializing {}",  String.valueOf(e));
      throw new SerializationException(e);
    }
  }
}
