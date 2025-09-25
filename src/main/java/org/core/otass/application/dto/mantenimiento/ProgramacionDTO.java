package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ProgramacionDTO {
    private Integer programacionId;
    private Integer tipoActividadId;
    private Integer actividadId;
    private LocalDateTime fechaInicio;
    private Integer placaId;
    private Integer cuadrillaId;
    
}
