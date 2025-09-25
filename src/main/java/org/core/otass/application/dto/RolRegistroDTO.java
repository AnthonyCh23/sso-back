package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO modelo de creacion de Rol")
public class RolRegistroDTO {
    private Integer id;
    private String nombre;
    private String codigo;
    private String descripcion;
    private Integer sistemaId;
    private Integer epsId;
    private Boolean estado;
    private Integer usuarioId;
    private Integer paginaActual;
    private Integer itemsPorPagina;
}
