package org.core.otass.application.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LogAuditoriaSeguridadRequestDTO {
    private Integer epsId;
    private Integer modulo;
    private Integer accion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer usuario;
    private Integer paginaActual;
    private Integer itemsPorPagina;
}