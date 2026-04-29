package com.gs.ftt.streaming.common.serialization;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;
@lombok.extern.slf4j.Slf4j
public class JsonSerializer<T> implements Serializer<T> {

  private final ObjectMapper objectMapper;

  private Charset encoding = StandardCharsets.UTF_8;

  public JsonSerializer(){
    this.objectMapper = new ObjectMapper();
  }

  @Override
  public void configure(Map configs, boolean isKey) {
    Serializer.super.configure(configs, isKey);
  }

  @Override
  public byte[] serialize(String topic, T data) {
    if(KafkaConstants.NO_KEYS_FLAG.equals(String.valueOf(data))){
      throw new SerializationException(KafkaConstants.NO_KEYS_MESSAGE);
    }
    String stringData;
    try {
      if (data == null){
        return new byte[]{};
      }
      else{
        stringData = this.objectMapper.writeValueAsString(data);
        return stringData.getBytes(encoding);
      }

    }
    catch (JsonProcessingException e) {
      log.info("Inconvenient deserializing {}",  String.valueOf(e));
      throw new SerializationException("Inconvenient deserializing object of type " + data.getClass().getName());
    }
  }

}
