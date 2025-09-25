package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar respuestade rol por Usuario")
public class RolListadoDTO {
    private Integer rolId;
    private String nombre;
    private String codigo;
    private String descripcion;
    private Boolean nActivo;
    private Integer epsId;
    private Integer sistemaId;
}
