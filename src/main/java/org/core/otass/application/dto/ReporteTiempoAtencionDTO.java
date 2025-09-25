package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ReporteTiempoAtencionDTO {
    private String numeroOrden;
    private String cuadrilla;
    private String supervisor;
    private String tipoServicio;
    private String servicio;
    private LocalDateTime fechaGeneracionOrden;
    private LocalDateTime fechaAsignacion;
    private Integer numeroReasignaciones;
    private LocalDateTime fechaCierre;
    private Long tiempoAtencionMinutos; // minutos

    public String getTiempoAtencionFormateado() {
    if (tiempoAtencionMinutos == null) return "-";
    long horas = tiempoAtencionMinutos / 60;
    long minutos = tiempoAtencionMinutos % 60;
    if (horas > 0) {
        return horas + " hrs " + minutos + " min";
    } else {
        return minutos + " min";
    }
}
}