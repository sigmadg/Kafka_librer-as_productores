package com.gs.ftt.producer.util;

import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.Callback;
import org.apache.kafka.clients.producer.RecordMetadata;

@Slf4j
public class HandlerCallBack<K, V> implements Callback {

    private final ErrorHandler<K> errorHandler;
    private final String topic;
    private final K key;
    private final String valueStringCopy;
    private final V value;
    private final ProducerCircuitBreaker circuitBreaker;
    private final String id;
    private final SuccessHandler<K, V> successHandler;

    public HandlerCallBack(String id, SuccessHandler<K, V> successHandler, ErrorHandler<K> errorHandler,
                           ProducerCircuitBreaker circuitBreaker,
                           String topic, K key, V value, String valueStringCopy) {
        this.errorHandler = errorHandler;
        this.successHandler = successHandler;
        this.key = key;
        this.valueStringCopy = valueStringCopy;
        this.value = value;
        this.topic = topic;
        this.circuitBreaker = circuitBreaker;
        this.id = id;

    }

    @Override
    public void onCompletion(RecordMetadata metadata, Exception exception) {
        if (exception != null) {
            log.info("Inconvenient with message publication, wasn't published {}", this.id);
            this.errorHandler.handle(this.id, this.topic, key, valueStringCopy, exception);
            log.info("User error handler executed successfully {}", this.id);
            this.circuitBreaker.fail();
        } else {
            if (successHandler != null) {
                this.successHandler.handle(this.id, this.topic, this.key, this.value);
                log.info("User success handler executed successfully {}", this.id);
            } else {
                log.debug("you didn't assign a success handler!");
            }
            log.info("Message successfully published to kafka {}", this.id);
            this.circuitBreaker.success();
        }

    }
}
