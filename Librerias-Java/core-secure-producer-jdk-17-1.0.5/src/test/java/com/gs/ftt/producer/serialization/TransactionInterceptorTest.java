package com.gs.ftt.producer.serialization;

import com.gs.ftt.producer.interceptors.TransactionInterceptor;
import com.gs.ftt.producer.mocks.AvroDtoEnTest;
import com.gs.ftt.producer.mocks.AvroDtoEsTest;
import com.gs.ftt.producer.mocks.EventDtoTest;
import com.gs.ftt.producer.models.ProducerProperties;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;


class TransactionInterceptorTest {

  private TransactionInterceptor transactionInterceptor;


  @BeforeEach
  void setUp() {
    ProducerProperties producerProperties= new ProducerProperties();
    transactionInterceptor= new TransactionInterceptor(producerProperties);
  }

  @Test
  void onSendEvent() {
    EventDtoTest eventDtoTest= new EventDtoTest();
    ProducerRecord<Object, Object> producerRecord = new ProducerRecord<>("topic", eventDtoTest);
    transactionInterceptor.onSend(producerRecord);

  }
  @Test
  void onSendAvroEs() {
    AvroDtoEsTest avroDtoTest= new AvroDtoEsTest();
    ProducerRecord<Object, Object> producerRecord = new ProducerRecord<>("topic", avroDtoTest);
    transactionInterceptor.onSend(producerRecord);

  }

  @Test
  void onSendAvroEn() {
    AvroDtoEnTest avroDtoTest= new AvroDtoEnTest();
    ProducerRecord<Object, Object> producerRecord = new ProducerRecord<>("topic", avroDtoTest);
    transactionInterceptor.onSend(producerRecord);

  }
  @Test
  void  onAcknowledgement(){
    RecordMetadata metadata= null;
    Exception exception= new Exception("error");
    transactionInterceptor.onAcknowledgement(metadata,exception);
  }
  @Test
  void close(){
    transactionInterceptor.close();
  }
  @Test
  void configure(){
    transactionInterceptor.configure(new HashMap<>());
  }
}