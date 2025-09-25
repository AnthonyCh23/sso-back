package org.core.otass.application.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdenTrabajoListadoDTO {
    private Integer id;
    private String numeroOrden;
    private String tipoOrdenDescripcion;
    private String estadoOrdenTrabajoDescripcion;
    private String direccion;
    private String supervisorDescripcion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaFinalizacion;
    private String tipoServicioDescripcion;
    private String datosComplementariosDireccion;
    private String estadoOrdenTrabajoColor;
    private String numeroConexion;
    private String servicio;
    private String prioridad;
    private String colorRGB; 
    private String nombreCuadrilla;
}
