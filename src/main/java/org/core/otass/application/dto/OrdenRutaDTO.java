package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdenRutaDTO {

    private Integer idOrdenTrabajoCuadrilla;
    private Integer idOrdenTrabajo;
    private String numeroOrden;
    private String cliente;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String ubicacionReferencia;
    private String estado;
    private LocalDateTime dFechaInicio;
    private LocalDateTime dFechaFinalizacion;
    private String direccionOrden;
    private Long orden;
    private String modoServicio;
    private LocalDateTime fechaCreacion;
    private SupervisorDTO supervisor;
    private String colorEstado;
    private String colorPrioridad;
    private String prioridad;
    private String conexion;
    private String usuReporte;
    private String tipoServicio;
    private String servicio;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrdenRutaDTO that = (OrdenRutaDTO) o;
        return Objects.equals(idOrdenTrabajo, that.idOrdenTrabajo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idOrdenTrabajo);
    }
}