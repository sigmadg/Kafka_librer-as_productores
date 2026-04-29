package com.gs.ftt.producer.circuit.breaker;


import com.gs.ftt.producer.circuit.breaker.states.CircuitBreakerState;
import com.gs.ftt.producer.circuit.breaker.states.CloseState;
import com.gs.ftt.producer.circuit.breaker.states.HalfOpenState;
import com.gs.ftt.producer.circuit.breaker.states.OpenState;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProducerCircuitBreaker {

  private CircuitBreakerState state;
  private final CircuitBreakerConfig config;
  @Getter
  private final Stats circuitStats;
  public ProducerCircuitBreaker(CircuitBreakerConfig config){
    this.config = config;
    this.state = new CloseState(this, this.config);
    this.circuitStats = new Stats(config);
  }

  public boolean isOpen(){
    return this.state.getBreakerStateType() == BreakerStateEnum.OPEN;
  }

  public void success(){
    log.debug("Success, state {}", this.state.getBreakerStateType().toString());
    this.state.callSucceeded();
  }

  public void fail(){
    log.debug("Failed, state {}", this.state.getBreakerStateType().toString());
    this.state.callFailed();
  }

  public synchronized void moveState(BreakerStateEnum nextState){
    log.debug("Cambiando estado {}", nextState.toString());
    switch(nextState){
      case CLOSED:
        this.state = new CloseState(this, this.config);
        break;
      case HALF_OPEN:
        this.state = new HalfOpenState(this, this.config);
        break;
      case OPEN:
        this.state = new OpenState(this, this.config);
        break;
    }
  }

}
