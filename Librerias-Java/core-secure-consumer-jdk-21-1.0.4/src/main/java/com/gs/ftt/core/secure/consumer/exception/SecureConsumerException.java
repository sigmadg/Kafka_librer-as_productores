package com.gs.ftt.core.secure.consumer.exception;

public class SecureConsumerException extends RuntimeException {
  public SecureConsumerException(String message) {
    super(message);
  }
  public SecureConsumerException(String message, Throwable cause) {
    super(message);
    initCause(cause);
  }

}
