package com.gs.ftt.producer.mocks;

import com.gs.ftt.streaming.common.model.EventAvro;
import com.gs.ftt.streaming.common.model.TransactionAvro;

public class AvroDtoEnTest implements EventAvro {

  @Override
  public TransactionAvro getTransaction() {
    return new TransactionAvro();
  }
}
