package org.core.otass.application.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
@Schema(description = "DTO para listar los sistemas por usuario")
public class ListarSistemaRequestDTO {

    @NotNull(message = "El ID del eps es obligatorio")
    @Schema(example = "1")
    private Integer epsId;

    @Schema(example = "1")
    private Integer usuarioId;

}
