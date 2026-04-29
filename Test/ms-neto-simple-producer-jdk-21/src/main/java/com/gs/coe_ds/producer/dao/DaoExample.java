package com.gs.coe_ds.producer.dao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DaoExample {


  public void saveSuccess(String message, String id, String topic) {
    log.info("I´m in Dao");
    log.info("Sucess publication in topic: {}, With ID: {}, Saving message:  {}", topic, id, message);
  }

  public void saveError(String message, String id, String topic, String key) {
    log.info("I´m in Dao");
    log.info("Error publication in topic: {}, With ID: {}, Saving message: {}", topic, id , message);
  }


}
