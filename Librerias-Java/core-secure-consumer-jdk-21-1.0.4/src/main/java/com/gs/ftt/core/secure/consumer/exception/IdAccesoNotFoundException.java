package com.gs.ftt.core.secure.consumer.exception;

public class IdAccesoNotFoundException extends RuntimeException {

  public IdAccesoNotFoundException(){
    super("No se envió el header con el id de acceso");
  }

}
