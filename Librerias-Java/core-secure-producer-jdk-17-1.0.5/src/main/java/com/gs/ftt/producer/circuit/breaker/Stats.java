package com.gs.ftt.producer.circuit.breaker;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;


@Slf4j
public class Stats {

  private static final Integer TOTAL_PERCENTAGE = 100;

  private final int windowSize;
  @Getter
  protected int[] failures;
  @Getter
  protected int[] calls;
  private Integer lastCall;
  @Getter
  private Integer callCount;

  public Stats(CircuitBreakerConfig circuitBreakerConfig){
    this.windowSize = circuitBreakerConfig.getWindowSize();
    this.failures = new int[this.windowSize];
    this.calls = new int[this.windowSize];
    this.callCount = 0;
  }

  public synchronized void addCall(boolean success){

    int currentCall;

    long lCurrentCall = CircuitUtil.getSecond();

    if (lCurrentCall < Integer.MIN_VALUE || lCurrentCall > Integer.MAX_VALUE) {
      // fuera de rango para int, usar el último valor conocido para evitar saltos extraños
      log.warn("current call out of expected int range {}", lCurrentCall);
      currentCall = (this.lastCall != null) ? this.lastCall : 0;
    } else {
      currentCall = Math.toIntExact(lCurrentCall);
    }

    if (this.lastCall == null){
      this.lastCall = currentCall;
    }

    int elapseTime = currentCall - this.lastCall;
    if (elapseTime < 0) {
      // no retroceder el tiempo; considerar mismo segundo
      elapseTime = 0;
      currentCall = this.lastCall;
    }

    if(elapseTime > this.windowSize){
      this.reset(currentCall);
      elapseTime = 0;
    }
    log.debug("Elapsed {} last={} current={}", elapseTime, this.lastCall, currentCall);

    if(elapseTime == 0) {
      // mismo segundo
      this.checkFailure(success);
    } else {
      log.debug("recorriendo {}", elapseTime);
      int[] failuresAux = new int[this.windowSize];
      int[] callsAux = new int[this.windowSize];
      for(int i=0; i < windowSize - elapseTime; i++){
        failuresAux[elapseTime + i] = failures[i];
        callsAux[elapseTime + i] = calls[i];
      }
      int removedTotalCalls = 0;
      for(int i=windowSize - elapseTime; i < windowSize; i++){
        removedTotalCalls += calls[i];
      }
      this.callCount -= removedTotalCalls;
      this.failures = failuresAux;
      this.calls = callsAux;
      this.checkFailure(success);
    }
    this.callCount++;
    this.lastCall = currentCall;
  }

  public void checkFailure(boolean success){
    // registrar llamada en el bucket actual (índice 0)
    this.calls[0]++;
    if(!success){
      this.failures[0]++;
    }
  }

  public synchronized void reset(Integer currentCall){
    this.failures = new int[this.windowSize];
    this.calls = new int[this.windowSize];
    this.lastCall = currentCall;
    this.callCount = 0;
  }

  public int getFailureRate(){
    int failed = 0;
    int localCallCount = this.callCount;
    int[] localFailures = new int[this.windowSize];
    System.arraycopy(this.failures, 0, localFailures, 0, this.windowSize);
    for (int i=0; i < this.windowSize; i++){
      failed += localFailures[i];
    }
    if (localCallCount == 0) {
      return 0;
    }
    return (failed * TOTAL_PERCENTAGE) / localCallCount;
  }

  public int getSuccessRate(){
    int failed = 0;
    int localCallCount = this.callCount;
    int[] localFailures = new int[this.windowSize];
    System.arraycopy(this.failures, 0, localFailures, 0, this.windowSize);

    for (int i=0; i < this.windowSize; i++){
      failed += localFailures[i];
    }
    if (localCallCount == 0) {
      return TOTAL_PERCENTAGE;
    }
    return TOTAL_PERCENTAGE - ((failed * TOTAL_PERCENTAGE) / localCallCount);
  }


}
