package org.core.otass.application.dto;

import lombok.Data;
import java.time.LocalDateTime;
import org.core.otass.application.util.Constantes;

@Data
public class EficienciaCuadrillaDetalleDTO {
    private Integer id;
    private String numeroOrden;
    private String cuadrilla;
    private String numeroConexion;
    private String supervisor;
    private String tipoServicio;
    private String servicio;
    private String tiempoEstimadoAtencion;
    private LocalDateTime fechaCreacionOrd;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private LocalDateTime fechaProgramacion;
    private LocalDateTime fechaCreacion;
    private String estadoOrdenTrabajoDescripcion;

    private int reasignaciones;
    private Long tiempoEnPausaMinutos;
    private Long tiempoAtencionProgramadoMinutos;
    private Long tiempoAtencionEjecutadoMinutos;
    private Double indicadorEficiencia;

    public String getFechaInicioStr() {
        return fechaInicio == null ? "" : fechaInicio.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }
    public String getFechaFinStr() {
        return fechaFin == null ? "" : fechaFin.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }
    // Constructor para el JPA (solo los 8 primeros campos)
    public EficienciaCuadrillaDetalleDTO(
        Integer id,
        String numeroOrden,
        String cuadrilla,
        String numeroConexion,
        String supervisor,
        String tipoServicio,
        String servicio,
        String tiempoEstimadoAtencion,
        LocalDateTime fechaCreacionOrd,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        LocalDateTime fechaProgramacion,
        LocalDateTime fechaCreacion,
        String estadoOrdenTrabajoDescripcion
    ) {
        this.id = id;
        this.numeroOrden = numeroOrden;
        this.cuadrilla = cuadrilla;
        this.numeroConexion = numeroConexion;
        this.supervisor = supervisor;
        this.tipoServicio = tipoServicio;
        this.servicio = servicio;
        this.tiempoEstimadoAtencion = tiempoEstimadoAtencion;
        this.fechaCreacionOrd = fechaCreacionOrd;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaProgramacion = fechaProgramacion;
        this.fechaCreacion = fechaCreacion;
        this.estadoOrdenTrabajoDescripcion = estadoOrdenTrabajoDescripcion;
    }
}