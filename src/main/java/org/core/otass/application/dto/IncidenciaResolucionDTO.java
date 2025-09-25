package org.core.otass.application.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.core.otass.application.util.Constantes;

import lombok.Data;

@Data
public class IncidenciaResolucionDTO {
    private Integer id;
    private String numeroOrden;
    private String nombreCuadrilla;
    private String numeroConexion;
    private String circuito;
    private String servicio;
    private String direccionReferencia;
    private LocalDateTime fechaGeneracion;
    private LocalDateTime fechaDerivacion;
    private LocalDateTime fechaCierre;

    // Estos campos se llenan después en el service
    private LocalDateTime fechaLlegadaCampo;
    private LocalDateTime fechaInicioCampo;
    private LocalDateTime fechaFinalizacionCampo;
    private Long tiempoResolucionMinutos;

    // Constructor usado por JPQL
    public IncidenciaResolucionDTO(
        Integer id,
        String numeroOrden,
        String nombreCuadrilla,
        String numeroConexion,
        String circuito,
        String servicio,
        String direccionReferencia,
        LocalDateTime fechaGeneracion,
        LocalDateTime fechaDerivacion,
        LocalDateTime fechaCierre
    ) {
        this.id = id;
        this.numeroOrden = numeroOrden;
        this.nombreCuadrilla = nombreCuadrilla;
        this.numeroConexion = numeroConexion;
        this.circuito = circuito;
        this.servicio = servicio;
        this.direccionReferencia = direccionReferencia;
        this.fechaGeneracion = fechaGeneracion;
        this.fechaDerivacion = fechaDerivacion;
        this.fechaCierre = fechaCierre;
    }

    // Constructor vacío (recomendado)
    public IncidenciaResolucionDTO() {}

    public String getFechaGeneracionFormateada() {
        return fechaGeneracion != null ? fechaGeneracion.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE)) : "-";
    }
    public String getFechaDerivacionFormateada() {
        return fechaDerivacion != null ? fechaDerivacion.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE)) : "-";
    }
    public String getFechaCierreFormateada() {
        return fechaCierre != null ? fechaCierre.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE)) : "-";
    }
    public String getFechaLlegadaCampoFormateada() {
        return fechaLlegadaCampo != null ? fechaLlegadaCampo.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE)) : "-";
    }
    public String getFechaInicioCampoFormateada() {
        return fechaInicioCampo != null ? fechaInicioCampo.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE)) : "-";
    }
    public String getFechaFinalizacionCampoFormateada() {
        return fechaFinalizacionCampo != null ? fechaFinalizacionCampo.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE)) : "-";
    }
    public String getNombreCuadrillaAsignada() {
        return nombreCuadrilla != null ? nombreCuadrilla : "Sin asignar";
    }
    public String getNumeroConexionStr() {
        return numeroConexion != null ? numeroConexion : "0000000";
    }
    public String getTiempoResolucionHorasMinutos() {
        if (fechaLlegadaCampo != null && fechaFinalizacionCampo != null) {
            long minutos = java.time.Duration.between(fechaLlegadaCampo, fechaFinalizacionCampo).toMinutes();
            long horas = minutos / 60;
            long mins = minutos % 60;
            long segs = java.time.Duration.between(fechaLlegadaCampo, fechaFinalizacionCampo).getSeconds() % 60;
            return String.format("%dh %dm %ds", horas, mins, segs);
        }
        return "-";
    }
}
