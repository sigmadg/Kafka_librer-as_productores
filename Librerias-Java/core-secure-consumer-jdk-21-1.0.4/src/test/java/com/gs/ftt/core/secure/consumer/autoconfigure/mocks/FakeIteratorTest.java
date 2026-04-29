package com.gs.ftt.core.secure.consumer.autoconfigure.mocks;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import java.util.Iterator;


public class FakeIteratorTest implements Iterator<ConsumerRecord<Object, Object>> {

  public int count = 0;

  public ConsumerRecord<Object, Object> consumerRecord;

  public FakeIteratorTest(ConsumerRecord<Object, Object> consumerRecord){
    this.consumerRecord = consumerRecord;
  }


  @Override
  public boolean hasNext() {
    if(this.count < 1){
      return true;
    }
    return false;
  }

  @Override
  public ConsumerRecord<Object, Object> next() {
    if(this.count < 1){
      this.count += 1;
      return this.consumerRecord;
    }
    return null;
  }
}
