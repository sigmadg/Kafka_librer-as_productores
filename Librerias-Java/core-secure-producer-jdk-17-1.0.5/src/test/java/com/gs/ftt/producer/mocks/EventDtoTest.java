package com.gs.ftt.producer.mocks;

import com.gs.ftt.streaming.common.model.Event;
import com.gs.ftt.streaming.common.model.Transaccion;

public class EventDtoTest implements Event {
  @Override
  public Transaccion getTransaccion() {
    return new Transaccion();
  }
}
