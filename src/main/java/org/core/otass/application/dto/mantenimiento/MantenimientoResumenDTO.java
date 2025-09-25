package org.core.otass.application.dto.mantenimiento;

public record MantenimientoResumenDTO(
    Integer mantenimientoId,
    String numeroMantenimiento,
    String tipoMantenimientoNombre,
    String tipoProgramacion,
    String accesorioCodigo,
    String accesorioNombre
) {}
