package com.gs.ftt.producer;

import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.configuration.SecurePublicationTask;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import com.gs.ftt.streaming.common.util.ErrorUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.core.task.TaskRejectedException;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class ProducerWrapper<K, V> implements SecureProducer<K, V> {

  private final KafkaProducer<K, V> producer;
  private final String topic;
  private final ErrorHandler<K> errorHandler;
  private final ProducerCircuitBreaker circuitBreaker;
  private final SuccessHandler<K, V> successHandler;
  private final boolean immutable;

  public ProducerWrapper(KafkaProducer<K, V> producer, String topic,
                         SuccessHandler<K, V> successHandler, ErrorHandler<K> errorHandler,
                         ProducerCircuitBreaker circuitBreaker, Boolean immutable){
    this.producer = producer;
    this.topic = topic;
    this.errorHandler = errorHandler;
    this.circuitBreaker = circuitBreaker;
    this.successHandler = successHandler;
    this.immutable = immutable;
  }

  public String send(V message){
    return this.send(null, message);
  }

  public String send(K key, V message){
    String folio = UUID.randomUUID().toString();

    try{
      CompletableFuture.supplyAsync(()->{
        SecurePublicationTask<K, V> task = new SecurePublicationTask<>(producer, topic, successHandler, errorHandler, key, message,
            this.circuitBreaker, folio, immutable);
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
