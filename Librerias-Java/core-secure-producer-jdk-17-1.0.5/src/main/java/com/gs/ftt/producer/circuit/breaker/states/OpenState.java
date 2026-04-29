package com.gs.ftt.producer.circuit.breaker.states;

import com.gs.ftt.producer.circuit.breaker.BreakerStateEnum;
import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.circuit.breaker.constants.CircuitBreakerConstants;

public class OpenState implements CircuitBreakerState{

  private final BreakerStateEnum state;
  private final ProducerCircuitBreaker circuitBreaker;
  private final int threshold;
  private final int minumumNumberOfCalls;
  private final long openStateEndTimestamp;


  public OpenState(ProducerCircuitBreaker circuitBreaker, CircuitBreakerConfig circuitBreakerConfig) {
    this.state = BreakerStateEnum.OPEN;
    this.circuitBreaker = circuitBreaker;
    this.threshold = circuitBreakerConfig.getThreshold();
    this.minumumNumberOfCalls = circuitBreakerConfig.getMinimumNumberOfCalls();
    this.openStateEndTimestamp = System.nanoTime() + CircuitBreakerConstants.MILLI_2_NANO_FACTOR
            * circuitBreakerConfig.getOpenStateDuration();
  }

  @Override
  public void callFailed() {
    this.circuitBreaker.getCircuitStats().addCall(false);
  }

  @Override
  public void callSucceeded() {
    this.circuitBreaker.getCircuitStats().addCall(true);
    if(this.circuitBreaker.getCircuitStats().getCallCount() < this.minumumNumberOfCalls){
      return;
    }
    if(this.circuitBreaker.getCircuitStats().getSuccessRate() > this.threshold ){
      this.circuitBreaker.moveState(BreakerStateEnum.CLOSED);
    }
  }

  @Override
  public BreakerStateEnum getBreakerStateType() {
    if(System.nanoTime() > openStateEndTimestamp){
      this.circuitBreaker.moveState(BreakerStateEnum.HALF_OPEN);
      return BreakerStateEnum.HALF_OPEN;
    }
    return this.state;
  }
}
