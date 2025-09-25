package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
public class CopiarAccesosRequestDTO {
    
    @Schema(example = "epsId")
    private Integer  epsId;

    @Schema(example = "sistemaId")
    private Integer  sistemaId;

    @Schema(example = "usuarioId")
    private Integer  usuarioId;
    
    @Schema(example = "usuarioCopiarId")
    private Integer  usuarioCopiarId;

    @Schema(example = "usuarioRegistroId")
    private Integer  usuarioRegistroId;
    
}
