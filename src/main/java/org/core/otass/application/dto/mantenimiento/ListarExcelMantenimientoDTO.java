package org.core.otass.application.dto.mantenimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListarExcelMantenimientoDTO {
    private Integer mantenimientoId;
    private String numeroOrden;
    private String tipoMantenimiento;
    private String accesorioNombre;
    private String accesorioCodigo;
    private String direccion;
    private String referencia;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String circuito;
    private String ubigeo;
    private String tipoServicio;
    private String servicio;
    private LocalDateTime fechaInicio;
    private String tipoActividad;
    private String numeroOrdenTrabajo;
    private String vehiculo;
    private String cuadrilla;
}
