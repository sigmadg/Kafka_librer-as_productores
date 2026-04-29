package com.gs.ftt.streaming.common.util;

public final class ErrorUtil {

  private ErrorUtil(){
    // Empty constructor
  }

  public static String getCause(Throwable error){
    StringBuilder errorMessage = new StringBuilder(error.getMessage());
    Throwable cause = error.getCause();
    while (cause != null){
      errorMessage.append(" ").append(cause.getMessage());
      cause = cause.getCause();
    }
    return errorMessage.toString();
  }


}
