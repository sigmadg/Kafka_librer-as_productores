package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GenericTransaction {
  private String id;
  @JsonAlias({"dateTime", "fechaHora"})
  private String fechaHora;
  @JsonAlias({"name", "nombre"})
  private String nombre;
  @JsonAlias({"action", "accion"})
  private String accion;
  @JsonAlias({"processStartDate", "fechaInicioProceso"})
  private String fechaInicioProceso;
  @JsonAlias({"processEndDate", "fechaFinProceso"})
  private String fechaFinProceso;
}
