package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;
import org.core.otass.application.util.Constantes;
import lombok.Data;

@Data
public class ReporteTrabajoDTO {
    private String numeroOrden;
    private String conexion;
    private String cliente;
    private String circuito;
    private String servicio;
    private String estado;
    private LocalDateTime fechaGeneracion;
    private Long tiempoAtencionMinutos; // Calculado en el Service
    private String valorizacionOrden; // Por ahora en blanco o null
    private String direccion;
    private LocalDateTime fechaAsignacion;

    public String getFechaGeneracion() {
        return fechaGeneracion == null ? "" : fechaGeneracion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getFechaAsignacion() {
    return fechaAsignacion == null 
        ? "-" 
        : fechaAsignacion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }


    public ReporteTrabajoDTO(
        String numeroOrden, 
        String conexion, 
        String cliente, 
        String circuito, 
        String servicio, 
        String estado, 
        LocalDateTime fechaGeneracion, 
        Long tiempoAtencionMinutos, 
        String valorizacionOrden,
        String direccion,
        LocalDateTime fechaAsignacion
        ) {
        this.numeroOrden = numeroOrden;
        this.conexion = conexion;
        this.cliente = cliente;
        this.circuito = circuito;
        this.servicio = servicio;
        this.estado = estado;
        this.fechaGeneracion = fechaGeneracion;
        this.tiempoAtencionMinutos = tiempoAtencionMinutos;
        this.valorizacionOrden = valorizacionOrden;
        this.direccion = direccion;
        this.fechaAsignacion = fechaAsignacion;
    }
}
