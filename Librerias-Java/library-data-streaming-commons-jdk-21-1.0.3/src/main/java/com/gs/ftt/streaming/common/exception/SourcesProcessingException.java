package com.gs.ftt.streaming.common.exception;

public class SourcesProcessingException extends RuntimeException {

  public SourcesProcessingException(){
    super("Inconvenient processing properties sources");
  }

  public SourcesProcessingException(String message){
    super(message);
  }

}
