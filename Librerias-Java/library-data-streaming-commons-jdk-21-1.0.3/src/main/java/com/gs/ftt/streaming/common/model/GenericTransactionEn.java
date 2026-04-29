package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class GenericTransactionEn {

  @JsonProperty("dateTime")
  public abstract String getFechaHora();
  @JsonProperty("name")
  public abstract String getNombre();
  @JsonProperty("action")
  public abstract String getAccion();
  @JsonProperty("processStartDate")
  public abstract String getFechaInicioProceso();
  @JsonProperty("processEndDate")
  public abstract String getFechaFinProceso();
}
