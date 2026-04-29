
package com.gs.ftt.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.task.TaskExecutor;

@ExtendWith(MockitoExtension.class)
class ProducerWrapperTest {

  private ProducerWrapper<String, String> producerWrapper;
  private KafkaProducer<String, String> producer;
  private ErrorHandler errorHandler;
  private SuccessHandler successHandler;
  private TaskExecutor taskExecutor;
  private ObjectMapper objectMapper;
  private ProducerCircuitBreaker circuitBreaker;
  private ThreadLocal<String> threadLocal;


  @BeforeEach
  public void setUp() {
    this.producer = Mockito.mock(KafkaProducer.class);
    this.taskExecutor = Mockito.mock(TaskExecutor.class);
    this.objectMapper = Mockito.mock(ObjectMapper.class);
    this.circuitBreaker = Mockito.mock(ProducerCircuitBreaker.class);
    this.errorHandler = Mockito.mock(ErrorHandler.class);
    this.producerWrapper = new ProducerWrapper<>(producer,"TP-FAKE", successHandler, errorHandler, this.circuitBreaker, true);
  }


  @Test
  public void sendWithoutKey(){
    Assertions.assertThatNoException().isThrownBy(()->{
      this.producerWrapper.send("message");
    });
  }

  @Test
  public void sendWithKey(){
    Assertions.assertThatNoException().isThrownBy(()->{
      this.producerWrapper.send("key", "message");
    });
  }

  @Test
  public void sucessWithKey(){

    Assertions.assertThatNoException().isThrownBy(()->{
      this.producerWrapper.send("key", "message");
    });
  }

  @Test
  public void sucess(){

    Assertions.assertThatNoException().isThrownBy(()->{
      this.producerWrapper.send("message");
    });
  }

}
