package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
public class UsuarioEliminarRequestDTO {

    @Schema(example = "usuarioId")
    private Integer  usuarioId;
    
    @Schema(example = "usuarioMod")
    private Integer  usuarioMod;

    @Schema(example = "esEliminado")
    private Boolean  esEliminado;


}
