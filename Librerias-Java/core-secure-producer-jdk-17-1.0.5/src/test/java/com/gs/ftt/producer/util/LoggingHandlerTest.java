package com.gs.ftt.producer.util;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.gs.ftt.producer.exception.SecureProducerException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.List;

class LoggingHandlerTest {

  @Test
  void handle() {

    // get Logback Logger
    Logger logger = (Logger) LoggerFactory.getLogger(LoggingHandler.class);

    // create and start a ListAppender
    ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
    listAppender.start();

    // add the appender to the logger
    // addAppender is outdated now
    logger.addAppender(listAppender);

    SecureProducerException secureProducerException = new SecureProducerException("secureProducerException");
    LoggingHandler loggingHandler = new LoggingHandler();


    loggingHandler.handle("id", "topic", "key", "message", secureProducerException);

    // JUnit assertions
    List<ILoggingEvent> logsList = listAppender.list;
    Assertions.assertThat(logsList.get(0).getMessage())
        .isEqualTo("Inconvenient sending message to kafka id, topic, key, message, secureProducerException");

  }
}