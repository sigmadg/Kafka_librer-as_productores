package com.gs.ftt.producer.circuit.breaker;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class ProducerCircuitBreakerTest {

    @Test
    void isOpen() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        producerCircuitBreaker.isOpen();
    }

    @Test
    void closeState() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        for (int i = 0; i < 10; i++){
            producerCircuitBreaker.success();
        }
        Assertions.assertThat(producerCircuitBreaker.isOpen()).isFalse();
    }

    @Test
    void openState() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        for (int i = 0; i < 10; i++){
            producerCircuitBreaker.fail();
        }
        Assertions.assertThat(producerCircuitBreaker.isOpen()).isTrue();
    }

    @Test
    void openStateDuration() throws InterruptedException {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        for (int i = 0; i < 10; i++){
            producerCircuitBreaker.fail();
        }
        Assertions.assertThat(producerCircuitBreaker.isOpen()).isTrue();
        Thread.sleep(5000L);
        Assertions.assertThat(producerCircuitBreaker.isOpen()).isFalse();
    }

    @Test
    void stats() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        for (int i = 0; i < 6; i++){
            producerCircuitBreaker.success();
        }
        for (int i = 0; i < 4; i++){
            producerCircuitBreaker.fail();
        }
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getCallCount()).isEqualTo(10);
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getFailureRate()).isEqualTo(40);
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getSuccessRate()).isEqualTo(60);
    }

    @Test
    void statsSliding() throws InterruptedException {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        for (int i = 0; i < 6; i++){
            producerCircuitBreaker.success();
        }
        Thread.sleep(10000);
        for (int i = 0; i < 4; i++){
            producerCircuitBreaker.fail();
        }
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getCallCount()).isEqualTo(4);
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getFailureRate()).isEqualTo(100);
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getSuccessRate()).isEqualTo(0);
        Assertions.assertThat(producerCircuitBreaker.isOpen()).isEqualTo(false);
    }

    @Test
    void Sliding() throws InterruptedException {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        for (int i = 0; i < 6; i++){
            producerCircuitBreaker.success();
        }
        Thread.sleep(10000);
        for (int i = 0; i < 4; i++){
            producerCircuitBreaker.fail();
        }
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getCallCount()).isEqualTo(4);
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getFailureRate()).isEqualTo(100);
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getSuccessRate()).isEqualTo(0);
        Assertions.assertThat(producerCircuitBreaker.isOpen()).isEqualTo(false);
    }

    @Test
    void SlidingArray() throws InterruptedException {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setWindowSize(5);
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);
        for (int i = 0; i < 6; i++){
            producerCircuitBreaker.success();
        }
        Thread.sleep(10000);
        for (int i = 0; i < 4; i++){
            producerCircuitBreaker.fail();
        }
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getFailures()).isEqualTo(new int[]{
                4,0,0,0,0
        });
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getCallCount()).isEqualTo(4);
    }

    @Test
    void SlidingRight() throws InterruptedException {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setWindowSize(5);
        config.setMinimumNumberOfCalls(10);
        config.setThreshold(60);
        config.setOpenStateDuration(5000L);
        ProducerCircuitBreaker producerCircuitBreaker = new ProducerCircuitBreaker(config);

        for (int i = 0; i < 5; i++){
            producerCircuitBreaker.fail();
        }
        // pasan dos segundos
        Thread.sleep(2000);
        for (int i = 0; i < 4; i++){
            producerCircuitBreaker.fail();
        }
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getFailures()).isEqualTo(new int[]{
                4,0,5,0,0
        });

        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getCallCount()).isEqualTo(9);
        Assertions.assertThat(producerCircuitBreaker.getCircuitStats().getFailureRate()).isEqualTo(100);

    }


}