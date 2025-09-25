package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;
import org.core.otass.application.util.Constantes;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReporteTrabajoCanceladoDTO {
    private String numeroOrden;
    private String cuadrilla;
    private String responsableCuadrilla;
    private String motivoCancelacion;
    private LocalDateTime fechaGeneracion;
    private LocalDateTime fechaCancelacion;
    private String conexion;
    private String cliente;
    private String direccion;
    private String detalle;
    private Long tiempoHastaCancelacionMinutos;
    // Constructor usado por JPQL (sin el campo calculado)
    public ReporteTrabajoCanceladoDTO(
        String numeroOrden,
        String cuadrilla,
        String responsableCuadrilla,
        String motivoCancelacion,
        LocalDateTime fechaGeneracion,
        LocalDateTime fechaCancelacion,
        String conexion,
        String cliente,
        String direccion,
        String detalle
    ) {
        this.numeroOrden = numeroOrden;
        this.cuadrilla = cuadrilla;
        this.responsableCuadrilla = responsableCuadrilla;
        this.motivoCancelacion = motivoCancelacion;
        this.fechaGeneracion = fechaGeneracion;
        this.fechaCancelacion = fechaCancelacion;
        this.conexion = conexion;
        this.cliente = cliente;
        this.direccion = direccion;
        this.detalle = detalle;
    }

    // Constructor completo usado en el service
    public ReporteTrabajoCanceladoDTO(
        String numeroOrden,
        String cuadrilla,
        String responsableCuadrilla,
        String motivoCancelacion,
        LocalDateTime fechaGeneracion,
        LocalDateTime fechaCancelacion,
        Long tiempoHastaCancelacionMinutos,
        String conexion,
        String cliente,
        String direccion,
        String detalle
    ) {
        this.numeroOrden = numeroOrden;
        this.cuadrilla = cuadrilla;
        this.responsableCuadrilla = responsableCuadrilla;
        this.motivoCancelacion = motivoCancelacion;
        this.fechaGeneracion = fechaGeneracion;
        this.fechaCancelacion = fechaCancelacion;
        this.tiempoHastaCancelacionMinutos = tiempoHastaCancelacionMinutos;
        this.conexion = conexion;
        this.cliente = cliente;
        this.direccion = direccion;
        this.detalle = detalle;
    }

    // Métodos para formatear fechas
    public String getFechaGeneracionFormateada() {
        return fechaGeneracion == null ? "-" : fechaGeneracion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getFechaCancelacionFormateada() {
        return fechaCancelacion == null ? "-" : fechaCancelacion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getTiempoHastaCancelacionFormateado() {
        return tiempoHastaCancelacionMinutos == null ? "-" : tiempoHastaCancelacionMinutos + " min";
    }
}
