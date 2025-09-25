package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;
import org.core.otass.application.util.Constantes;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TiempoAtencionOrdenDTO {
    private String numeroOrden;
    private String cuadrilla;
    private String responsableCuadrilla;
    private String servicioLista;
    private LocalDateTime fechaGenera;
    private LocalDateTime fechaAsigna;
    private String numeroReasignaciones;
    private LocalDateTime fechaReasigna;
    private LocalDateTime fechaHorCier;
    private Long tiempoHastaCancelacionMinutos;

    public TiempoAtencionOrdenDTO(
            String numeroOrden,
            String cuadrilla,
            String responsableCuadrilla,
            String servicioLista,
            LocalDateTime fechaGenera,
            LocalDateTime fechaAsigna,
            String numeroReasignaciones,
            LocalDateTime fechaReasigna,
            LocalDateTime fechaHorCier,
            Long tiempoHastaCancelacionMinutos) {
        this.numeroOrden = numeroOrden;
        this.cuadrilla = cuadrilla;
        this.responsableCuadrilla = responsableCuadrilla;
        this.servicioLista = servicioLista;
        this.fechaGenera = fechaGenera;
        this.fechaAsigna = fechaAsigna;
        this.numeroReasignaciones = numeroReasignaciones;
        this.fechaReasigna = fechaReasigna;
        this.fechaHorCier = fechaHorCier;
        this.tiempoHastaCancelacionMinutos = tiempoHastaCancelacionMinutos;
    }

    public TiempoAtencionOrdenDTO(
            String numeroOrden,
            String cuadrilla,
            String responsableCuadrilla,
            String servicioLista,
            LocalDateTime fechaGenera,
            LocalDateTime fechaAsigna,
            String numeroReasignaciones,
            LocalDateTime fechaReasigna,
            LocalDateTime fechaHorCier) {
        this.numeroOrden = numeroOrden;
        this.cuadrilla = cuadrilla;
        this.responsableCuadrilla = responsableCuadrilla;
        this.servicioLista = servicioLista;
        this.fechaGenera = fechaGenera;
        this.fechaAsigna = fechaAsigna;
        this.numeroReasignaciones = numeroReasignaciones;
        this.fechaReasigna = fechaReasigna;
        this.fechaHorCier = fechaHorCier;
    }

    public String getFechaGeneracion() {
        return fechaGenera == null ? "-"
                : fechaGenera.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getFechaAsignacion() {
        return fechaAsigna == null ? "-"
                : fechaAsigna.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getFechaReasignacion() {
        return fechaReasigna == null ? "-"
                : fechaReasigna.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getFechaHoraCierre() {
        return fechaHorCier == null ? "-"
                : fechaHorCier.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }

    public String getTiempoHastaCancelacion() {
        if (tiempoHastaCancelacionMinutos == null) {
            return "-";
        }

        long horas = tiempoHastaCancelacionMinutos / 60;
        long minutos = tiempoHastaCancelacionMinutos % 60;

        StringBuilder sb = new StringBuilder();
        if (horas > 0) {
            sb.append(horas).append(" h ");
        }
        sb.append(minutos).append(" m");

        return sb.toString().trim();
    }


}
