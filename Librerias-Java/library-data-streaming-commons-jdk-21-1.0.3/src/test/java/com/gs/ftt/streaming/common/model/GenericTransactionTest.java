package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class GenericTransactionTest {

  @Test
  public void testGenericTransaction() throws JsonProcessingException {

    GenericTransaction genericTransaction = new GenericTransaction();
    genericTransaction.setId("Id");
    genericTransaction.setFechaHora("FechaHora");
    genericTransaction.setNombre("Nombre");
    genericTransaction.setAccion("Accion");
    genericTransaction.setFechaInicioProceso("FechaInicioProceso");
    genericTransaction.setFechaFinProceso("FechaFinProceso");


    GenericEvent genericEvent = new GenericEvent();
    genericEvent.setOperacion("Operacion");
    genericEvent.setTransaccion(genericTransaction);



    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.addMixIn(GenericEvent.class, GenericEventEn.class);
    objectMapper.addMixIn(GenericTransaction.class, GenericTransactionEn.class);
    String data = objectMapper.writeValueAsString(genericEvent);
    objectMapper.readValue(data, GenericEvent.class);

  }

}
