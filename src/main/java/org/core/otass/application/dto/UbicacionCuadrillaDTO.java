package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UbicacionCuadrillaDTO {
    private Integer cuadrillaId;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String icono;
    private String color;
    private String nombreCuadrilla;
    private String numeroOrden;
    private String estadoOrden;
    private Integer cantidadOrdenes;
    private LocalTime horaInicio; // Primera hora del día
    private LocalTime horaFin; // Última hora del día
    private String codigoColorOrdenes;
}
