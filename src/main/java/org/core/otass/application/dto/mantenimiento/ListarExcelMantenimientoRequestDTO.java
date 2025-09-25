package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDate;


import lombok.Data;

@Data
//@EqualsAndHashCode(callSuper = false)
public class ListarExcelMantenimientoRequestDTO {
    private Integer epsId;

    private Integer tipoMantenimientoId;
    private Integer tipoProgramacionId;
    private LocalDate fechaInicio;
}
