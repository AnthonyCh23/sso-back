package org.core.otass.application.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class AuditoriaRequestDTO {
    private Integer epsId;
    private Integer accionId;
    private Integer moduloId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer usuarioId;
    private Integer pagina;
    private Integer tamanioPagina;
}
