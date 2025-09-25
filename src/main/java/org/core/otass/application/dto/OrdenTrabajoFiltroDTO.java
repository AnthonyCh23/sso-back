package org.core.otass.application.dto;

import java.time.LocalDate;

public record OrdenTrabajoFiltroDTO (
    Integer epsId,
    Integer tipoOrden,
    Integer estadoOrden,
    Boolean esIncidente,
    Integer departamento,
    Integer provincia,
    Integer distrito,
    Integer circuito,
    LocalDate fechaInicio,
    LocalDate fechaFinalizacion,
    Integer prioridad,
    Integer  pagina,
    Integer  tamanioPagina,
    String numeroOrden
) {}
