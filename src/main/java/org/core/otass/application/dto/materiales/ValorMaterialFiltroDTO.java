package org.core.otass.application.dto.materiales;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ValorMaterialFiltroDTO {
    private Integer epsId;
    private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;
}
