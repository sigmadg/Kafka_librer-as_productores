package com.gs.ftt.producer.circuit.breaker.states;

import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import org.junit.jupiter.api.Test;

class CloseStateTest {

    @Test
    void callFailed() {
        CircuitBreakerConfig circuitBreakerConfig= new CircuitBreakerConfig();
        ProducerCircuitBreaker circuitBreaker=new  ProducerCircuitBreaker(circuitBreakerConfig);
        CloseState closeState= new CloseState(circuitBreaker,circuitBreakerConfig);
        closeState.callFailed();
    }
    @Test
    void callFailed2() {
        CircuitBreakerConfig circuitBreakerConfig= new CircuitBreakerConfig();
        circuitBreakerConfig.setMinimumNumberOfCalls(1);
        circuitBreakerConfig.setThreshold(101);
        ProducerCircuitBreaker circuitBreaker=new  ProducerCircuitBreaker(circuitBreakerConfig);
        CloseState closeState= new CloseState(circuitBreaker,circuitBreakerConfig);
        closeState.callFailed();
    }

    @Test
    void callSucceeded() {
        CircuitBreakerConfig circuitBreakerConfig= new CircuitBreakerConfig();
        ProducerCircuitBreaker circuitBreaker=new  ProducerCircuitBreaker(circuitBreakerConfig);
        CloseState closeState= new CloseState(circuitBreaker,circuitBreakerConfig);
        closeState.callSucceeded();
    }

    @Test
    void getBreakerStateType() {
        CircuitBreakerConfig circuitBreakerConfig= new CircuitBreakerConfig();
        ProducerCircuitBreaker circuitBreaker=new  ProducerCircuitBreaker(circuitBreakerConfig);
        CloseState closeState= new CloseState(circuitBreaker,circuitBreakerConfig);
        closeState.getBreakerStateType();

    }
}