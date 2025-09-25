package org.core.otass.application.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "DTO para listar los usuarios por eps")
public class ListarEpsPorUsuarioRequestDTO {
    @NotNull(message = "El usuario es obligatorio")
    @Schema(example = "1")
    private int usuarioId;
}
