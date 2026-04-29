package com.gs.ftt.producer.serialization;

import com.gs.ftt.streaming.common.serialization.JsonDeserializer;
import com.gs.ftt.streaming.common.serialization.JsonSerializer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LlaveSerdeTest {

  @Test
  public void testSerde(){

    LlaveSerde llaveSerde = new LlaveSerde();

    Assertions.assertThat(llaveSerde.deserializer().getClass()).isEqualTo(JsonDeserializer.class);
    Assertions.assertThat(llaveSerde.serializer().getClass()).isEqualTo(JsonSerializer.class);

  }

  @Test
  public void testAccesoDeserializer(){

    AccesoDeserializer deserializer = new AccesoDeserializer();

    Assertions.assertThat(deserializer.getClass()).isAssignableTo(JsonDeserializer.class);
  }


}

