package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDateTime;

public record ProgramacionResumenDTO(
    Integer id,
    Integer tipoActividadId,
    Integer actividadId,
    LocalDateTime fechaInicio,
    String numeroOrdenTrabajo,
    Integer placaId,
    Integer cuadrillaId
) {}
