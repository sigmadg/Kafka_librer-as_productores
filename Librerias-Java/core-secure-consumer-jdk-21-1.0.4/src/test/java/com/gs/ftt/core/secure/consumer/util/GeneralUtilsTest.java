package com.gs.ftt.core.secure.consumer.util;


import com.gs.ftt.core.secure.consumer.config.CustomCustomerListenerKafka;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class GeneralUtilsTest {

  @Test
  public void isNullOrEmptyTest(){

    Assertions.assertThat(GeneralUtils.isNullOrEmpty("")).isTrue();
    Assertions.assertThat(GeneralUtils.isNullOrEmpty(null)).isTrue();
    Assertions.assertThat(GeneralUtils.isNullOrEmpty(" ")).isTrue();
    Assertions.assertThat(GeneralUtils.isNullOrEmpty("x")).isFalse();
  }

  @MetaAnotatedAnotation
  public static void listener(){
    // This method is just for testing purposes
  }
  @CustomCustomerListenerKafka(name="test-2")
  public static void listener2(){
    // This method is just for testing purposes
  }

  @Test
  public void getConsumerMetadata() throws NoSuchMethodException {

    Method method = GeneralUtilsTest.class.getDeclaredMethod("listener");
    CustomCustomerListenerKafka listener = GeneralUtils.getConsumerMetadata(method);
    Assertions.assertThat(listener.name()).isEqualTo("prueba");
  }

  @Test
  public void getConsumerMetadata2() throws NoSuchMethodException {

    Method method = GeneralUtilsTest.class.getDeclaredMethod("listener2");
    CustomCustomerListenerKafka listener = GeneralUtils.getConsumerMetadata(method);
    Assertions.assertThat(listener.name()).isEqualTo("test-2");
  }

}