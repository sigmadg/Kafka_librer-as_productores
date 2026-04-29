package com.gs.coe_ds.producer.service;

import com.gs.ftt.producer.SecureProducer;
import com.gs.neto.tiendas.sion.cloud.v1.model.ventas.add.Operacion;
import com.gs.neto.tiendas.sion.cloud.v1.model.ventas.add.VentasAdd;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class VentasAddServices {

  private SecureProducer<Object, VentasAdd> ventasAdd;

  public VentasAddServices(
      @Autowired(required = false) @Qualifier("ventas-add") SecureProducer<Object, VentasAdd> ventasAdd) {
    this.ventasAdd = ventasAdd;
  }

  public String ventasAdd(VentasAdd ventasAdd) {
    if (this.ventasAdd != null) {
      this.ventasAdd.send(ventasAdd);
    }
    else {
      log.info("No producer available");
    }
    return UUID.randomUUID().toString();
  }
}
