package com.gs.ftt.producer.circuit.breaker;

import com.gs.ftt.producer.circuit.breaker.constants.CircuitBreakerConstants;

public final class CircuitUtil {

  private CircuitUtil(){
    // Empty constructor
  }

  public static long getSecond(){
    return System.nanoTime() / CircuitBreakerConstants.NANOSECONDS_FACTOR;
  }

}
