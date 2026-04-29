package com.gs.ftt.producer.mocks;

import com.gs.ftt.streaming.common.model.AvroEvent;
import com.gs.ftt.streaming.common.model.TransaccionAvro;

public class AvroDtoEsTest implements AvroEvent {
  @Override
  public TransaccionAvro getTransaccion() {
    return new TransaccionAvro();
  }
}
