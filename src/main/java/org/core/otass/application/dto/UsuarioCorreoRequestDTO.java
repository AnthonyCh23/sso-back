package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "DTO para listar los usuarios por empresa")
public class UsuarioCorreoRequestDTO {
   @NotNull(message = "La empresa es importante para la consulta")
    @Schema(example = "1")
    private Integer epsId; 
    @Schema(example = "nombre")
    private String nombre; 
}
