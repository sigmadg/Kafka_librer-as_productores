package com.gs.ftt.producer.util;

import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;

class HandlerCallBackTest {

    @Test
    void onCompletion() {
        ErrorHandler errorHandler = new ErrorHandler() {
            @Override
            public void handle(String id, String topic, Object key, String message, Throwable error) {

            }
        };

        CircuitBreakerConfig config = new CircuitBreakerConfig();
        ProducerCircuitBreaker circuitBreaker= new ProducerCircuitBreaker(config);
        HandlerCallBack handlerCallBack= new HandlerCallBack<>(
            "id", null, errorHandler,circuitBreaker,"teste","test","test", "test");
        RecordMetadata metadata= null;
        Exception exception= new Exception();
        handlerCallBack.onCompletion(metadata,exception);
    }

    @Test
    void onSuccessCompletion() {
        SuccessHandler successHandler = new SuccessHandler<>() {
            @Override
            public void handle(String id, String topic, Object key, Object message) {

            }
        };
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        ProducerCircuitBreaker circuitBreaker= new ProducerCircuitBreaker(config);
        HandlerCallBack handlerCallBack = new HandlerCallBack<>("test",
            successHandler, null, circuitBreaker,
            "teste","test","test", "test");
        RecordMetadata metadata= null;
        Exception exception= null;
        handlerCallBack.onCompletion(metadata,exception);
    }
    @Test
    void onSuccessCompletionWithoutCallback() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        ProducerCircuitBreaker circuitBreaker= new ProducerCircuitBreaker(config);
        HandlerCallBack handlerCallBack = new HandlerCallBack<>("test",
            null, null, circuitBreaker,
            "teste","test","test", "test");
        RecordMetadata metadata= null;
        Exception exception= null;
        handlerCallBack.onCompletion(metadata,exception);
    }
}