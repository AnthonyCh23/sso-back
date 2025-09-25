package org.core.otass.application.dto.catastro;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CatastroActivoFiltroDTO {
    private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;
    private String numeroOrden;
    private Integer epsId;
}