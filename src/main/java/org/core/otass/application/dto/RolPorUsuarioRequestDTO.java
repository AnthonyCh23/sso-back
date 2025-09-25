package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema
public class RolPorUsuarioRequestDTO {
    private Integer empresaId;
    private Integer rolId;
    private Integer usuarioId;
    private Integer usuarioRegId;
    private Integer sistemaId;
    private Boolean activo;
    private Boolean isEmpty;
}
