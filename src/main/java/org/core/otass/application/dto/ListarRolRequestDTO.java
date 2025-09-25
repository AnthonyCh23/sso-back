package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "DTO para listar los roles del usuario")
public class ListarRolRequestDTO {
    @NotNull(message = "El id del usuario es obligatorio")
    @Schema(example = "19")
    private int id;

}
