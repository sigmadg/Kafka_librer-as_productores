package com.gs.ftt.producer.circuit.breaker.states;

import com.gs.ftt.producer.circuit.breaker.BreakerStateEnum;
import com.gs.ftt.producer.circuit.breaker.CircuitBreakerConfig;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HalfOpenState implements CircuitBreakerState{

  private int success;
  private int failures;
  private final BreakerStateEnum state;
  private final int allowedRequests;
  private final ProducerCircuitBreaker circuitBreaker;


  public HalfOpenState(ProducerCircuitBreaker circuitBreaker, CircuitBreakerConfig circuitBreakerConfig){
    this.state = BreakerStateEnum.HALF_OPEN;
    this.circuitBreaker = circuitBreaker;
    this.allowedRequests = circuitBreakerConfig.getPermittedHalfOpenState();
  }


  public boolean checkExpiredState(){
    return false;
  }

  @Override
  public void callFailed() {
    if(this.checkExpiredState()){
      return;
    }
    this.failures++;
    if(this.failures > (this.allowedRequests - 1) ){
      log.debug("too much inconvenient opening circuit");
      this.circuitBreaker.moveState(BreakerStateEnum.OPEN);
    }
  }

  @Override
  public void callSucceeded() {
    if(this.checkExpiredState()){
      return;
    }
    this.success++;
    if(this.success > (this.allowedRequests - 1) ){
      log.debug("now we can close the circuit");
      this.circuitBreaker.moveState(BreakerStateEnum.CLOSED);
    }
  }

  @Override
  public BreakerStateEnum getBreakerStateType() {
    return this.state;
  }
}
