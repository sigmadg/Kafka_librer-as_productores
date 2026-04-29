package com.gs.ftt.producer.circuit.breaker.states;

import com.gs.ftt.producer.circuit.breaker.BreakerStateEnum;

public interface CircuitBreakerState {
  void callFailed();
  void callSucceeded();
  BreakerStateEnum getBreakerStateType();
}
