package com.gs.ftt.producer;

import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.configuration.SecurePublicationTask;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import com.gs.ftt.streaming.common.model.GenericEvent;
import com.gs.ftt.streaming.common.model.GenericTransaction;
import com.gs.ftt.streaming.common.util.ErrorUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.core.task.TaskRejectedException;

import java.util.concurrent.CompletableFuture;

@Slf4j
public class RetransmissionWrapper<K, V> implements SecureProducer<K, V> {

  private final KafkaProducer<K, V> producer;
  private final String topic;
  private final ErrorHandler<K> errorHandler;
  private final ProducerCircuitBreaker circuitBreaker;
  private final SuccessHandler<K, V> successHandler;

  public RetransmissionWrapper(KafkaProducer<K, V> producer, String topic,
                         SuccessHandler<K, V> successHandler, ErrorHandler<K> errorHandler,
                         ProducerCircuitBreaker circuitBreaker, Boolean immutable){
    this.producer = producer;
    this.topic = topic;
    this.errorHandler = errorHandler;
    this.circuitBreaker = circuitBreaker;
    this.successHandler = successHandler;
  }

  public String send(V message){
    return this.send(null, message);
  }

  public String send(K key, V  message){
    String folio;
    String originalTopic;
    if(GenericEvent.class.isAssignableFrom(message.getClass())){
      GenericTransaction transaccion = ((GenericEvent) message).getTransaccion();
      folio = transaccion.getId();
      originalTopic = String.format("TP-%s-%s",transaccion.getNombre(), transaccion.getAccion());
    } else {
      originalTopic = "";
      folio = "";
    }


    try {
      CompletableFuture.supplyAsync(()->{
       SecurePublicationTask<K, V> task = new SecurePublicationTask<>(producer, originalTopic, successHandler, errorHandler, key, message,
            this.circuitBreaker, folio, false);
       task.run();
       return null;
      });
    }
    catch(TaskRejectedException e){
      log.debug("Cannot register message into pool using handler: {}", ErrorUtil.getCause(e));
      this.errorHandler.handle(folio, this.topic, key, String.valueOf(message), e);
    }

    return folio;
  }

}
