package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MantenimientoResumenRequestDTO {
    private Integer epsId;
    private Integer tipoMantenimientoId;
    private Integer tipoProgramacionId;
    private LocalDate fechaInicio;
    private Integer pagina;
    private Integer tamanioPagina;
    
}
