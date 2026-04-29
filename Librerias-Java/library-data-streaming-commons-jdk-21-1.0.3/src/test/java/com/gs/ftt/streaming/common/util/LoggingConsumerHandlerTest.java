package com.gs.ftt.streaming.common.util;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import java.util.List;


@ExtendWith(MockitoExtension.class)
public class LoggingConsumerHandlerTest {

  @Test
  void testHandle(){

    Logger logger = (Logger) LoggerFactory.getLogger(LoggingConsumerHandler.class);
    ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
    listAppender.start();
    logger.addAppender(listAppender);

    LoggingConsumerHandler loggingConsumerHandler = new LoggingConsumerHandler();
    String topic = "my-topic";
    String exceptionText = "logging test error";
    String key = null;
    String value = "Hola";
    ConsumerRecord<Object, Object> record = new ConsumerRecord<>(topic, 0, 100, key, value);
    loggingConsumerHandler.handle(topic, List.of(record), new Exception(exceptionText));


    String exptectedLog = String.format("Inconvenience while consuming message to kafka  Topico: %s , Key: %s , Value: %s , Partition: %s , %s", topic, key, value, 0, exceptionText);

    Assertions.assertThat(listAppender.list.get(0).getFormattedMessage())
        .isEqualTo(exptectedLog);

  }
}
