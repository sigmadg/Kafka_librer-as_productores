package com.gs.coe_ds.producer.handlers;

import com.gs.coe_ds.producer.dao.DaoExample;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SuccessHandler<K, V> implements com.gs.ftt.producer.models.SuccessHandler<K, V> {

  public DaoExample daoExample;

  public SuccessHandler(DaoExample daoExample) {
    this.daoExample = daoExample;
  }

  @Override
  public void handle(String id, String topic, K key, V message) {
    log.info("Success handling sucess publication " + id + " " + topic + " " + key + " " + message);
    this.daoExample.saveSuccess(message.toString(), id, topic);
  }
}
