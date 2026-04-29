package com.gs.ftt.producer.circuit.breaker.states;

import com.gs.ftt.producer.circuit.breaker.BreakerStateEnum;
import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;

public class CloseState implements CircuitBreakerState{

  private final BreakerStateEnum state;
  private final int threshold;
  private final ProducerCircuitBreaker circuitBreaker;
  private final int minumumNumberOfCalls;

  public CloseState(ProducerCircuitBreaker circuitBreaker, CircuitBreakerConfig circuitBreakerConfig){
    this.state = BreakerStateEnum.CLOSED;
    this.circuitBreaker = circuitBreaker;
    this.threshold = circuitBreakerConfig.getThreshold();
    this.minumumNumberOfCalls = circuitBreakerConfig.getMinimumNumberOfCalls();
  }


  @Override
  public void callFailed() {
    this.circuitBreaker.getCircuitStats().addCall(false);
    if(this.circuitBreaker.getCircuitStats().getCallCount() < this.minumumNumberOfCalls){
      return;
    }
    if(this.circuitBreaker.getCircuitStats().getFailureRate() > this.threshold){
      this.circuitBreaker.moveState(BreakerStateEnum.OPEN);
    }
  }

  @Override
  public void callSucceeded() {
    this.circuitBreaker.getCircuitStats().addCall(true);
  }

  @Override
  public BreakerStateEnum getBreakerStateType() {
    return this.state;
  }
}
