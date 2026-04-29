package com.gs.ftt.producer.mocks;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

@Component
@DependsOn("secure-producer-autoconfig")
public class ProducerServiceMock {

  private KafkaProducer<String, String> kafkaProducer;

  public ProducerServiceMock(KafkaProducer<String, String> kafkaProducer){
    this.kafkaProducer = kafkaProducer;
  }


}
