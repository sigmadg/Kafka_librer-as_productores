package com.gs.ftt.core.secure.consumer.serialization.serde;

import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.streaming.common.serialization.JsonDeserializer;
import com.gs.ftt.streaming.common.serialization.JsonSerializer;
import org.apache.kafka.common.serialization.Serdes;

public class LlaveSerde extends Serdes.WrapperSerde<Access> {
  public LlaveSerde() {
    super(new JsonSerializer<>(), new JsonDeserializer<>(Access.class));
  }
}
