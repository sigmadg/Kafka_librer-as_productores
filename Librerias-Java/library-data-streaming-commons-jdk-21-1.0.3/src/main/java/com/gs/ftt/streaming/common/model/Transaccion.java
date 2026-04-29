package com.gs.ftt.streaming.common.model;


@lombok.Getter
@lombok.Setter
@lombok.AllArgsConstructor
@lombok.NoArgsConstructor
@lombok.ToString
public class Transaccion {
	// folio
	private String id;
	// fechaHora
	private String fechaHora;
	// nombre
	private String nombre;
	// accion
	private String accion;
	// fechaInicioProceso
	private String fechaInicioProceso;
	// fechaFinProceso
	private String fechaFinProceso;

}
