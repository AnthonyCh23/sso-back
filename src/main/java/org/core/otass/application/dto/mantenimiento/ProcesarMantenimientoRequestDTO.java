package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDate;

import lombok.Data;

@Data
public class ProcesarMantenimientoRequestDTO {
    private Integer epsId;
    private LocalDate fecha;
    private Integer usuarioId;
}
