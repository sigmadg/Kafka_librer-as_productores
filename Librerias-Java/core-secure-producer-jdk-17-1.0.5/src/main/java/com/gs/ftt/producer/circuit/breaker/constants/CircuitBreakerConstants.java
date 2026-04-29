package com.gs.ftt.producer.circuit.breaker.constants;

public final class CircuitBreakerConstants {
  public static final Integer DEFAULT_WINDOW_SIZE = 10;
  public static final Integer DEFAULT_THRESHOLD = 30;
  public static final Integer DEFAULT_PERMITTED_HALF_OPEN_STATE = 10;
  public static final Integer DEFAULT_MINIMUM_NUMBER_OF_CALLS = 5;
  public static final Long DEFAULT_OPEN_STATE_DURATION = 1000L;
  public static final long MILLI_2_NANO_FACTOR = 1_000_000L;

  public static final long NANOSECONDS_FACTOR = 1_000_000_000L;
  private CircuitBreakerConstants(){
    // Empty constructor
  }
}
