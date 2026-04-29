package com.gs.ftt.streaming.common.util;


import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class ClassNotFoundHandlerTest {

  @Test
  public void handleInstantiationProblemTest() throws IOException {

    JsonParser jsonParser = Mockito.mock(JsonParser.class);
    DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
    Class<?> instClass = ClassNotFoundHandlerTest.class;
    Object argument = Mockito.mock(Object.class);
    Throwable exception = Mockito.mock(Throwable.class);

    ClassNotFoundHandler notFoundHandler = new ClassNotFoundHandler();

    Logger logger = (Logger) LoggerFactory.getLogger(ClassNotFoundHandler.class);
    ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
    listAppender.start();
    logger.addAppender(listAppender);

    Mockito.when(ctxt.getParser()).thenReturn(jsonParser);
    String currentName = "exampleProperty";
    Mockito.when(jsonParser.getCurrentName()).thenReturn(currentName);

    notFoundHandler.handleInstantiationProblem(ctxt, instClass, argument, exception);

    String exptectedLog = String.format("class not found %s for attribute %s", instClass.getCanonicalName(), currentName);

    Assertions.assertThat(listAppender.list.get(0).getFormattedMessage())
        .isEqualTo(exptectedLog);
  }


}