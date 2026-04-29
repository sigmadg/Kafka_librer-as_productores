package com.gs.ftt.cipher.exception;

public class FieldAccessError extends RuntimeException {

  private final Exception cause;

  public FieldAccessError(Exception cause){
    this.cause = cause;
  }

  public FieldAccessError(String cause){
    super(cause);
    this.cause = null;
  }

  @Override
  public synchronized Exception getCause(){
    return this.cause;
  }



}
