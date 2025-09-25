package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "DTO para listar correo")
public class BuscarUsuarioPorCorreoRequestDTO {

    @NotNull(message = "El email del usuario es obligatorio")
    @Schema(example = "email usuario")
    private String email;

}
