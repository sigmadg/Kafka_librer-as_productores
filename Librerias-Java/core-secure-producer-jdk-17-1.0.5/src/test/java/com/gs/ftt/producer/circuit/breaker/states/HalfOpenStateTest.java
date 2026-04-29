package com.gs.ftt.producer.circuit.breaker.states;

import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HalfOpenStateTest {

    @Mock
    private ProducerCircuitBreaker producerCircuitBreaker;
    ;


    @Test
    void checkExpiredState() {
        CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();
        circuitBreakerConfig.setOpenStateDuration(10L);

        HalfOpenState halfOpenState = new HalfOpenState(producerCircuitBreaker, circuitBreakerConfig);
        halfOpenState.checkExpiredState();
    }

    @Test
    void checkExpiredStateFalse() throws InterruptedException {
        CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();
        circuitBreakerConfig.setOpenStateDuration(10L);
       HalfOpenState halfOpenState = new HalfOpenState(producerCircuitBreaker, circuitBreakerConfig);
        Thread.sleep(100);
        halfOpenState.checkExpiredState();

    }
    @Test
    void callFailedTrue() throws InterruptedException {
        CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();
        circuitBreakerConfig.setOpenStateDuration(10L);
        HalfOpenState halfOpenState = new HalfOpenState(producerCircuitBreaker, circuitBreakerConfig);
        Thread.sleep(100);
        halfOpenState.callFailed();

    }
    @Test
    void callFailedFalse() throws InterruptedException {
        CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();
        circuitBreakerConfig.setOpenStateDuration(10L);
        circuitBreakerConfig.setPermittedHalfOpenState(1);
        HalfOpenState halfOpenState = new HalfOpenState(producerCircuitBreaker, circuitBreakerConfig);
        halfOpenState.callFailed();

    }

    @Test
    void callSucceededTrue() throws InterruptedException {
        CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();
        circuitBreakerConfig.setOpenStateDuration(10L);
        HalfOpenState halfOpenState = new HalfOpenState(producerCircuitBreaker, circuitBreakerConfig);
        Thread.sleep(100);
        halfOpenState.callSucceeded();

    }
    @Test
    void callSucceededFalse() throws InterruptedException {
        CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();
        circuitBreakerConfig.setOpenStateDuration(10L);
        circuitBreakerConfig.setPermittedHalfOpenState(1);
        HalfOpenState halfOpenState = new HalfOpenState(producerCircuitBreaker, circuitBreakerConfig);
        halfOpenState.callSucceeded();

    }
    @Test
    void  getBreakerStateType(){
        CircuitBreakerConfig circuitBreakerConfig = new CircuitBreakerConfig();

        HalfOpenState halfOpenState = new HalfOpenState(producerCircuitBreaker, circuitBreakerConfig);
        halfOpenState.getBreakerStateType();
    }
}