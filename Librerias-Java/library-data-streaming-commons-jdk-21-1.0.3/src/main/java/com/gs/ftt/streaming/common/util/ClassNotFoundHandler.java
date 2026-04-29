package com.gs.ftt.streaming.common.util;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;


@Slf4j
public class ClassNotFoundHandler extends DeserializationProblemHandler {

  @Override
  public Object handleInstantiationProblem(DeserializationContext ctxt,
                                           Class<?> instClass,
                                           Object argument,
                                           Throwable t)
      throws IOException {
    log.info("class not found {} for attribute {}", instClass.getCanonicalName(), ctxt.getParser().getCurrentName() );
    return null;
  }


}
