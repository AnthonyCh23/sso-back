package org.core.otass.application.dto;

import java.util.List;

import lombok.Data;
@Data
public class TiempoMedioResolucionDTO {
    private Long minutosPromedio;
    private List<IncidenciaResolucionDTO> incidencias;

    public String getTiempoFormateado() {
        if (minutosPromedio == null) return "-";
        long horas = minutosPromedio / 60;
        long minutos = minutosPromedio % 60;
        return horas > 0 ? horas + "h " + minutos + "min" : minutos + "min";
    }
}
