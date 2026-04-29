package com.gs.ftt.streaming.common.model;


import com.gs.ftt.streaming.common.constant.KafkaConstants;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ModelTest {

  @Test
  public void testTransaccion(){
    Transaccion a1 = new Transaccion("folio", "fechaHora", "nombre", "accion", "fechaInicioProceso", "fechaFinProceso");
    Assertions.assertThat(a1.hashCode()).isNotEqualTo(0);
    Assertions.assertThat(a1.toString()).isNotEmpty();
  }

  @Test
  public void testConstantes(){
    Assertions.assertThat(KafkaConstants.ENABLE_IDEMPOTENCE_CONFIG).isNotNull();
    Assertions.assertThat(KafkaConstants.VALUE_SERIALIZER_CLASS_CONFIG).isNotNull();
    Assertions.assertThat(KafkaConstants.KEY_SERIALIZER_CLASS_CONFIG).isNotNull();
    Assertions.assertThat(KafkaConstants.VALUE_DESERIALIZER_CLASS_CONFIG).isNotNull();
    Assertions.assertThat(KafkaConstants.KEY_DESERIALIZER_CLASS_CONFIG).isNotNull();
  }

}
