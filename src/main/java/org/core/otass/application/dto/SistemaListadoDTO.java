package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar sistemas por Usuario")
public class SistemaListadoDTO {
    private Integer sistema;
    private String  nombre;
    private String  descripcion;
    private String  url;
}
