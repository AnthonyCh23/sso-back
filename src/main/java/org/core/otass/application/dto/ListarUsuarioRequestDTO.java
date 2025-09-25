package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "DTO para listar los usuarios")
public class ListarUsuarioRequestDTO {
    
    @NotNull(message = "El nombre del usuario es obligatorio")
    @Schema(example = "nombre usuario")
    private String nombreUsuario;

    @Schema(example = "contraseña")
    private String contrasenia;
 
}
