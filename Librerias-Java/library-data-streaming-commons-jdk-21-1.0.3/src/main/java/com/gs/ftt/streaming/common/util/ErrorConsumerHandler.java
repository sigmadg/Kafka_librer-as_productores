package com.gs.ftt.streaming.common.util;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import java.util.List;

public interface ErrorConsumerHandler<K,V>{

  void handle(String topic, List<ConsumerRecord<K, V>> records, Throwable error);

}
