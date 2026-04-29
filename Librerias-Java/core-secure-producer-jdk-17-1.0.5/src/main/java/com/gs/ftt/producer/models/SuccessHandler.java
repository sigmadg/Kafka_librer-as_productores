package com.gs.ftt.producer.models;

public interface SuccessHandler<K, V> {

  void handle(String id, String topic, K key, V message);

}
