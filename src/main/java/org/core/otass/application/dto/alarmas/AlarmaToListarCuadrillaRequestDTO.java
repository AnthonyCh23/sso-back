package org.core.otass.application.dto.alarmas;

import java.time.LocalDate;

import lombok.Data;

@Data
public class AlarmaToListarCuadrillaRequestDTO {
    private Integer epsId;
    private Integer tipoCuadrillaId;
    private Integer cuadrillaId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer  pagina;
    private Integer  tamanioPagina;
}
