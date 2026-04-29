package com.gs.ftt.producer.configuration;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;


@Slf4j
class MdcTaskDecoratorTest {

  @Test
  void decorate() {
    Logger logger = (Logger) LoggerFactory.getLogger(MdcTaskDecoratorTest.class);

    ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
    listAppender.start();

    logger.addAppender(listAppender);

    MDC.put("key", "value");

    Runnable runnable = new Runnable() {
      int counter = 0;
      public void run() {
        counter++;
        logger.info("Value {}", MDC.get("key"));
      }
    };

    Thread thread = new Thread(runnable);

    thread.start();
    try{
      thread.join();
    }
    catch (InterruptedException e) {
      e.printStackTrace();
    }

    Assertions.assertThat(listAppender.list.get(0).getFormattedMessage()).isEqualTo("Value null");

    MdcTaskDecorator decorator = new MdcTaskDecorator();
    Runnable decorated = decorator.decorate(runnable);

    Thread decoratedThread = new Thread(decorated);

    decoratedThread.start();
    try{
      decoratedThread.join();
    }
    catch (InterruptedException e) {
      e.printStackTrace();
    }

    Assertions.assertThat(listAppender.list.get(1).getFormattedMessage()).isEqualTo("Value value");


  }
}