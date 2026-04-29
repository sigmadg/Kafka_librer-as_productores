package com.gs.coe_ds.producer.controller;


import com.gs.coe_ds.producer.dto.ResultadoDto;
import com.gs.coe_ds.producer.service.VentasAddServices;
import com.gs.neto.tiendas.sion.cloud.v1.model.ventas.add.VentasAdd;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class AdminController {

	private VentasAddServices ventasAddServices;

	public AdminController(
            VentasAddServices ventasAddServices
						   )
	{
	this.ventasAddServices = ventasAddServices;
	}

	@PostMapping("/ventas-add")
	public ResponseEntity<ResultadoDto> ventasAdd(@RequestBody VentasAdd ventasAdd) {
		String uuidAsString = this.ventasAddServices.ventasAdd(ventasAdd);
		return ResponseEntity.ok(new ResultadoDto(uuidAsString,"Operacion Exitosa."));
	}
}
