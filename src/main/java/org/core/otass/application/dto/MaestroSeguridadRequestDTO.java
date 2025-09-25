package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para registrar nuevo maestro")
public class MaestroSeguridadRequestDTO {
    private Integer maestroSeguridadId;
    private Integer epsId;
    private Integer sistemaId;
    private Integer item;
    private String codigo;
    private String nombre;
    private String valor;
    private String descripcion;
    private Boolean estado;
    private Integer usuario;
    private Integer paginaActual;
    private Integer itemsPorPagina;
}
