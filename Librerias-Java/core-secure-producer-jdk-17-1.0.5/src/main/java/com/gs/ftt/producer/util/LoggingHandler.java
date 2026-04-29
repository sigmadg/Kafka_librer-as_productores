package com.gs.ftt.producer.util;

import com.gs.ftt.producer.models.ErrorHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoggingHandler implements ErrorHandler<Object> {


  @Override
  public void handle(String id, String topic, Object key, String message, Throwable error) {
    log.warn(
        String.format("Inconvenient sending message to kafka %s, %s, %s, %s, %s",
        id, topic, key, message, error.getMessage())
    );
  }
}
