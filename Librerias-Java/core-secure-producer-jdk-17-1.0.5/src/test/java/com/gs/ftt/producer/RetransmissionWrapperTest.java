package com.gs.ftt.producer;

import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import com.gs.ftt.streaming.common.model.GenericEvent;
import com.gs.ftt.streaming.common.model.GenericTransaction;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith({MockitoExtension.class})
class RetransmissionWrapperTest {

  private KafkaProducer<String, Object> producer = Mockito.mock(KafkaProducer.class);
  private String topic = "test-topic";
  private ErrorHandler<String> errorHandler = Mockito.mock(ErrorHandler.class);
  private ProducerCircuitBreaker circuitBreaker = Mockito.mock(ProducerCircuitBreaker.class);
  private SuccessHandler<String, Object> successHandler = Mockito.mock(SuccessHandler.class);

  private RetransmissionWrapper<String, Object> retransmissionWrapper;

  public RetransmissionWrapperTest(){
    this.retransmissionWrapper = new RetransmissionWrapper<>(producer, topic, successHandler, errorHandler, circuitBreaker, false);
  }

  @Test
  void send() {

    GenericEvent genericEvent = new GenericEvent();
    genericEvent.setOperacion("TestOperation");
    genericEvent.setTransaccion(new GenericTransaction());
    this.retransmissionWrapper.send("", genericEvent);

    this.retransmissionWrapper.send("", "not a GenericEvent");



  }

  @Test
  void testSend() {
  }
}