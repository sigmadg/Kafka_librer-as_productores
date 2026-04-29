package com.gs.ftt.producer.mocks;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.stereotype.Component;

@Component
public class NewProducerServiceMock {

  private KafkaProducer<String, String> kafkaProducer;

  private String otherField;

  public NewProducerServiceMock(KafkaProducer<String, String> kafkaProducer){
    this.kafkaProducer = kafkaProducer;

  }


}
