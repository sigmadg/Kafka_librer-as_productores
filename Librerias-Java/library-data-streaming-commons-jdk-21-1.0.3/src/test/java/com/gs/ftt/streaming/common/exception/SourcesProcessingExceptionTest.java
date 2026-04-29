package com.gs.ftt.streaming.common.exception;


import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SourcesProcessingExceptionTest {

  @Test
  public void testSourcesProcessingException(){
    SourcesProcessingException test = new SourcesProcessingException();
    SourcesProcessingException test2 = new SourcesProcessingException("x");
    Assertions.assertThat(test).isNotNull();
    Assertions.assertThat(test2).isNotNull();
  }
}