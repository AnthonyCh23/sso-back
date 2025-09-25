package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.core.otass.application.util.Constantes;

@Data
@AllArgsConstructor
public class TrabajoCanceladoDTO {
    private String numeroOrden;
    private String cuadrilla;
    private String responsableCuadrilla;
    private String motivoCancelacion;
    private LocalDateTime fechaGeneracion;
    private LocalDateTime fechaCancelacion;
    private Long tiempoHastaCancelacionMinutos;
    private String detalle;

    public String getFechaGeneracionStr() {
        return fechaGeneracion != null
            ? fechaGeneracion.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE))
            : "";
    }

    public String getFechaCancelacionStr() {
        return fechaCancelacion != null
            ? fechaCancelacion.format(DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE))
            : "";
    }
}
