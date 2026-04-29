package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class GenericEvent {

  @JsonAlias({"operation", "operacion"})
  private Object operacion;

  @Getter
  @JsonAlias({"transaccion", "transaction"})
  private GenericTransaction transaccion;
}

