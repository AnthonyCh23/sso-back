package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;

import org.core.otass.application.util.Constantes;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReporteTrasladoUnidadDTO {
    private String numeroOrden;
    private LocalDateTime fechaGeneracion;
    private String nroConexion;
    private String servicioLista;
    private String cuadrilla;
    private String tipoCuadrilla;
    private String tipoMovilidad;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaHoraCierre;
    private Long tiempoTraslado;
    private String mapaTraslado;

    public ReporteTrasladoUnidadDTO(
            String numeroOrden,
            LocalDateTime fechaGeneracion,
            String nroConexion,
            String servicioLista,
            String cuadrilla,
            String tipoCuadrilla,
            String tipoMovilidad,
            LocalDateTime fechaAsignacion,
            LocalDateTime fechaHoraCierre,
            Long tiempoTraslado,
            String mapaTraslado) {
        this.numeroOrden = numeroOrden;
        this.fechaGeneracion = fechaGeneracion;
        this.nroConexion = nroConexion;
        this.servicioLista = servicioLista;
        this.cuadrilla = cuadrilla;
        this.tipoCuadrilla = tipoCuadrilla;
        this.tipoMovilidad = tipoMovilidad;
        this.fechaAsignacion = fechaAsignacion;
        this.fechaHoraCierre = fechaHoraCierre;
        this.tiempoTraslado = tiempoTraslado;
        this.mapaTraslado = mapaTraslado;
    }

    public ReporteTrasladoUnidadDTO(
            String numeroOrden,
            LocalDateTime fechaGeneracion,
            String nroConexion,
            String servicioLista,
            String cuadrilla,
            String tipoCuadrilla,
            String tipoMovilidad,
            LocalDateTime fechaAsignacion,
            LocalDateTime fechaHoraCierre,
            String mapaTraslado) {
        this.numeroOrden = numeroOrden;
        this.fechaGeneracion = fechaGeneracion;
        this.nroConexion = nroConexion;
        this.servicioLista = servicioLista;
        this.cuadrilla = cuadrilla;
        this.tipoCuadrilla = tipoCuadrilla;
        this.tipoMovilidad = tipoMovilidad;
        this.fechaAsignacion = fechaAsignacion;
        this.fechaHoraCierre = fechaHoraCierre;
        this.mapaTraslado = mapaTraslado;
    }

    public LocalDateTime getFechaGeneracionRaw() {
        return fechaGeneracion;
    }

    public LocalDateTime getFechaAsignacionRaw() {
        return fechaAsignacion;
    }

    public LocalDateTime getFechaHoraCierreRaw() {
        return fechaHoraCierre;
    }

    public String getFechaGeneracion() {
        return fechaGeneracion == null ? "-" : fechaGeneracion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }
    public String getFechaAsignacion() {
        return fechaAsignacion == null 
            ? "-" 
            : fechaAsignacion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getFechaHoraCierre() {
        return fechaHoraCierre == null 
            ? "-" 
            : fechaHoraCierre.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getTiempoTraslado() {
        if (tiempoTraslado == null) {
            return "-";
        }

        long horas = tiempoTraslado / 60;
        long minutos = tiempoTraslado % 60;

        StringBuilder sb = new StringBuilder();
        if (horas > 0) {
            sb.append(horas).append(" h ");
        }
        sb.append(minutos).append(" m");

        return sb.toString().trim();
    }

}
