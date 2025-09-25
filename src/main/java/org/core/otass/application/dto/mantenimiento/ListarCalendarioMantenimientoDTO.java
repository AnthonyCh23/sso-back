package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListarCalendarioMantenimientoDTO {
    private Integer mantenimientoId;
    private String numeroOrdenMantenimiento;
    private Integer programacionId;
    private String numeroOrdenTrabajo;
    private LocalDateTime fechaInicio;
    private String accesorio;
    private String rgb;
    
}
