package com.gs.ftt.producer.circuit.breaker.exceptions;

public class OpenCircuitException extends RuntimeException {

  public OpenCircuitException(){
    super("Open state");
  }

}
