package com.gs.ftt.producer.circuit.breaker.states;

import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
@ExtendWith(MockitoExtension.class)
class OpenStateTest {
     OpenState openState;


    @Test
    void callSucceeded() {
        CircuitBreakerConfig circuitBreakerConfig= new CircuitBreakerConfig();
        circuitBreakerConfig.setMinimumNumberOfCalls(1);
        circuitBreakerConfig.setThreshold(1);
        ProducerCircuitBreaker circuitBreaker= new ProducerCircuitBreaker(circuitBreakerConfig);
        OpenState openState =new OpenState(circuitBreaker,circuitBreakerConfig) ;
        openState.callFailed();
        openState.callSucceeded();
    }
    @Test
    void callSucceeded2() {
        CircuitBreakerConfig circuitBreakerConfig= new CircuitBreakerConfig();
        circuitBreakerConfig.setMinimumNumberOfCalls(1);
        circuitBreakerConfig.setThreshold(101);
        ProducerCircuitBreaker circuitBreaker= new ProducerCircuitBreaker(circuitBreakerConfig);
        OpenState openState =new OpenState(circuitBreaker,circuitBreakerConfig) ;
      //  openState.callFailed();
        openState.callSucceeded();
    }

    @Test
    void getBreakerStateType() throws InterruptedException {
        CircuitBreakerConfig circuitBreakerConfig= new CircuitBreakerConfig();
        circuitBreakerConfig.setOpenStateDuration(10L);
        ProducerCircuitBreaker circuitBreaker= new ProducerCircuitBreaker(circuitBreakerConfig);
        OpenState openState =new OpenState(circuitBreaker,circuitBreakerConfig) ;
        Thread.sleep(100);
        openState.getBreakerStateType();
    }
}