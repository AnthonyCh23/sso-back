package org.core.otass.application.dto;



import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar los sistemas de acuerdo al usuario")

public class SistemaUsuarioListadoDTO {
    private Integer sistema;
    private String  nombre;
    private String  descripcion;
    private String  url;
    private Boolean esEliminado;
    private Integer sistemaporUsuario;
}