package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ReporteValoracionPeriodosDTO {
    private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;
    private Integer epsId;
    private String periodoValor;
}
