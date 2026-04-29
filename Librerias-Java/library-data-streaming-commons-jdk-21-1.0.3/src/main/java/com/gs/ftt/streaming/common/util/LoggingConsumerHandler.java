package com.gs.ftt.streaming.common.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import java.util.List;

@Slf4j
public class LoggingConsumerHandler implements ErrorConsumerHandler<Object,Object> {

  @Override
  public void handle(String topic, List<ConsumerRecord<Object, Object>> records, Throwable error) {

    for (ConsumerRecord<Object, Object> item : records) {
      log.info(
          String.format(
              "Inconvenience while consuming message to kafka  Topico: %s , Key: %s , Value: %s , Partition: %s , %s",
              topic,item.key(), item.value(),item.partition(), error.getMessage())
      );
      }
  }
}
