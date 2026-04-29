package com.gs.ftt.producer.exception;

/**
 * SecureProducerConfigException
 */
public class SecureProducerConfigException extends RuntimeException {
  /**
   * SecureProducerConfigException
   * @param message
   */
  public SecureProducerConfigException(String message) {
    super(message);
  }

  public SecureProducerConfigException(String message, Throwable cause) {
    super(message);
    this.initCause(cause);
  }
}
