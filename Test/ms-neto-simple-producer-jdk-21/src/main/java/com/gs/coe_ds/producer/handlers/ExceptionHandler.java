package com.gs.coe_ds.producer.handlers;
/*
import com.gs.coe_ds.producer.dao.DaoExample;
import com.gs.ftt.producer.models.ErrorHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ExceptionHandler implements ErrorHandler<String> {

  public DaoExample daoExample;

  public ExceptionHandler(DaoExample daoExample) {
    this.daoExample = daoExample;
  }

  @Override
  public void handle(String id, String topic, String key, String message, Throwable error) {
    log.warn(String.format("Error sending message %s %S %s %s", key, message, topic, error.getMessage()));
    this.daoExample.saveError(message, id, topic, key);
  }
}
*/