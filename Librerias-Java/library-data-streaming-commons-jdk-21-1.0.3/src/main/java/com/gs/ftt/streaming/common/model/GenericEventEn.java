package com.gs.ftt.streaming.common.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class GenericEventEn {
  @JsonProperty("operation")
  abstract Object getOperacion();
  @JsonProperty("transaction")
  abstract GenericTransaction getTransaccion();
}
