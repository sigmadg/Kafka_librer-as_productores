package com.gs.ftt.streaming.common.serialization;

import com.gs.ftt.streaming.common.model.TransaccionAvroTest;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.Decoder;
import org.apache.avro.specific.SpecificDatumReader;
import org.apache.kafka.common.errors.SerializationException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
public class AvroSerializerTest {

  private TransaccionAvroTest transacccion;
  private AvroSerializer<TransaccionAvroTest> avroSerializer;
  private AvroDeserializer<TransaccionAvroTest> avroDeserializer;

  @BeforeEach
  public void setUp() {
    this.transacccion = new TransaccionAvroTest();
    this.transacccion.setFolio("Folio");
    this.transacccion.setFechaHora("FechaHora");
    this.transacccion.setNombre("Nombre");
    this.transacccion.setAccion("Accion");
    this.transacccion.setFechaInicioProceso("FechaInicioProceso");
    this.transacccion.setFechaFinProceso("FechaFinProceso");
    this.transacccion.setLlave("Llave");
    this.avroSerializer = new AvroSerializer();
    this.avroDeserializer = new AvroDeserializer(TransaccionAvroTest.class);

  }

//  @Test
//  public void testSerializer(){
//
//    try(MockedConstruction<SpecificDatumReader> specificDatum = Mockito.mockConstruction(
//            SpecificDatumReader.class,(mock, context)->{
//
//
//              when(mock.getMils()).thenReturn(mils);
//            })) {
//      byte[] avroResult = this.avroSerializer.serialize("ignore", transacccion);
//
//      TransaccionAvroTest result = this.avroDeserializer.deserialize("ignore", avroResult);
//
//      Assertions.assertThat(result).isEqualTo(this.transacccion).usingComparator(new RecursiveComparator());
//    }
//    //testAvro.configure();
//  }

  @Test
  public void testSerializerNull(){
    byte[] result = this.avroSerializer.serialize("ignore", null);
    Assertions.assertThat(result).isEmpty();
  }

  @Test
  public void testErrorSerializer(){

    try(MockedConstruction<GenericDatumWriter> genericDatimWriter = Mockito.mockConstruction(
        GenericDatumWriter.class,(mock, context)->{
          Mockito.doThrow(IOException.class)
              .when(mock)
              .write(ArgumentMatchers.any(), ArgumentMatchers.any(BinaryEncoder.class));
        })){
      Assertions.assertThatExceptionOfType(SerializationException.class)
          .isThrownBy(
              ()->{
                this.avroSerializer.serialize("ignore", transacccion);
              }
          );
    }
    catch (Exception e){
      ;
    }
  }
  @Test
  public void testErrorCloseSerializer(){

    try(MockedConstruction<ByteArrayOutputStream> byteArray = Mockito.mockConstruction(
        ByteArrayOutputStream.class,(mock, context)->{
          Mockito.doThrow(IOException.class)
              .when(mock)
              .close();
        })){
      Assertions.assertThatExceptionOfType(SerializationException.class)
          .isThrownBy(
              ()->{
                this.avroSerializer.serialize("ignore", transacccion);
              }
          );
    }
    catch (Exception e){
      ;
    }
  }

  @Test
  public void testDeserializerEmpty(){

    TransaccionAvroTest result = this.avroDeserializer.deserialize("ignore", null);

    Assertions.assertThat(result).isNull();
  }

  @Test
  public void testErrorDeserializer(){

    byte[] avroResult = this.avroSerializer.serialize("ignore", transacccion);

    try(MockedConstruction<SpecificDatumReader> specificDatumReader = Mockito.mockConstruction(
        SpecificDatumReader.class,(mock, context)->{
          Mockito.doThrow(IOException.class)
              .when(mock)
              .read(ArgumentMatchers.any(), ArgumentMatchers.any(Decoder.class));
        })){
      Assertions.assertThatExceptionOfType(SerializationException.class)
          .isThrownBy(
              ()->{
                this.avroDeserializer.deserialize("ignore", avroResult);
              }
          );
    }
    catch (Exception e){
      ;
    }
  }
  @Test
  public void testUtil(){
    this.avroSerializer.close();
    this.avroSerializer.configure(new HashMap<>(), false);
    this.avroDeserializer.close();
    this.avroDeserializer.configure(new HashMap<>(), false);
  }
}
