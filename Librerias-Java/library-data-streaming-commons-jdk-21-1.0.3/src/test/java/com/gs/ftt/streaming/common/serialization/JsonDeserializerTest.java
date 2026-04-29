package com.gs.ftt.streaming.common.serialization;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.streaming.common.model.Transaccion;
import org.apache.kafka.common.errors.SerializationException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
public class JsonDeserializerTest {

  private JsonSerializer<Transaccion> serializer;
  private JsonDeserializer<Transaccion> deserializer;
  private Transaccion transaccion;

  @BeforeEach
  public void setUp(){
    this.serializer = new JsonSerializer<>();
    this.deserializer = new JsonDeserializer<>(Transaccion.class);
    this.transaccion = new Transaccion();
  }

  @Test
  public void testSerializeDeserialize(){
    this.serializer.configure(new HashMap(), false);
    byte[] transaccionBytes = this.serializer.serialize("x", this.transaccion);
    Transaccion result = this.deserializer.deserialize("x", transaccionBytes);
    Assertions.assertThat(this.transaccion).isEqualToComparingFieldByFieldRecursively(result);
  }

  @Test
  public void testSerializerNull(){
    Assertions.assertThat(this.serializer.serialize("x", null)).isEmpty();
  }

  @Test
  public void testSerializerError(){
    try(MockedConstruction<ObjectMapper> objectMapperMock = Mockito.mockConstruction(
        ObjectMapper.class,(mock, context)->{
          Mockito.doThrow(JsonProcessingException.class)
              .when(mock)
              .writeValueAsString(ArgumentMatchers.any());
        })
    ){

      Assertions.assertThatExceptionOfType(SerializationException.class)
          .isThrownBy(
              ()->{
                this.serializer = new JsonSerializer<>();
                this.serializer.serialize("x", this.transaccion);
              }
          );
    }
    catch (Exception e){
      ;
    }
  }

  @Test
  public void testDeserializerError(){
    try(MockedConstruction<ObjectMapper> objectMapperMock = Mockito.mockConstruction(
        ObjectMapper.class,(mock, context)->{
          Mockito.doThrow(JsonProcessingException.class)
              .when(mock)
              .readValue(ArgumentMatchers.anyString(), ArgumentMatchers.any(Class.class));
        })
    ){

      Assertions.assertThatExceptionOfType(SerializationException.class)
          .isThrownBy(
              ()->{
                this.deserializer = new JsonDeserializer<>(Transaccion.class);
                this.deserializer.deserialize("x", "dummy".getBytes());
              }
          );
    }
    catch (Exception e){
      ;
    }
  }

  @Test
  public void testObjectSerializer(){
    ObjectJsonSerializer objectSerializer = new ObjectJsonSerializer();
    byte[] transaccionBytes = objectSerializer.serialize("x", this.transaccion);
    Transaccion result = this.deserializer.deserialize("x", transaccionBytes);
    Assertions.assertThat(this.transaccion).isEqualToComparingFieldByFieldRecursively(result);
  }

}
