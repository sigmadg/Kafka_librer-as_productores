package com.gs.ftt.streaming.common.util;


import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.errors.ApiException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ErrorUtilTest {

  @Test
  public void getCauseTest(){
    String kafkaError = "error kafka";
    String kafkaApiError = "Kafka api error";
    KafkaException exception = new KafkaException(kafkaError, new ApiException(kafkaApiError));
    String result = ErrorUtil.getCause(exception);
    Assertions.assertThat(result).isEqualTo(kafkaError + " "  + kafkaApiError);
  }

}