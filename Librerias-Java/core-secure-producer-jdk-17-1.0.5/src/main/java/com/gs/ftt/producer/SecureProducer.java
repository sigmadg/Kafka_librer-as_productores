package com.gs.ftt.producer;

public interface SecureProducer<K, V>  {
  String send(K key, V mensaje);
  String send(V mensaje);
}
