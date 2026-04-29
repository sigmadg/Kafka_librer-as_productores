package com.gs.ftt.producer.serialization;

import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.streaming.common.serialization.JsonDeserializer;

public class AccesoDeserializer extends JsonDeserializer<Access> {
  public AccesoDeserializer(){
    super(Access.class);

  }
}
