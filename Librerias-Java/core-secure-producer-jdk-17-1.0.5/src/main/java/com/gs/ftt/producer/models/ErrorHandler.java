package com.gs.ftt.producer.models;

public interface ErrorHandler<K> {
  void handle(String id, String topic, K key, String message, Throwable error);
}
