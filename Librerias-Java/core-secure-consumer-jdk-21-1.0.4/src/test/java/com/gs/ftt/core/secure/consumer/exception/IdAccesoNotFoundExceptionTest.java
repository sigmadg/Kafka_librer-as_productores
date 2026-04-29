package com.gs.ftt.core.secure.consumer.exception;


import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IdAccesoNotFoundExceptionTest {

  @Test
  public void testIdAccesoNotFoundException(){
    IdAccesoNotFoundException test = new IdAccesoNotFoundException();
    Assertions.assertThat(test).isNotNull();
  }
}