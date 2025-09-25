package org.core.otass.application.dto.valorizacion;

import lombok.Data;

@Data
public class ValoracionesDetalleRequestDTO {
    private Integer epsId;
    private Integer ordenTrabajoId;
    private Integer tipoValorId;
}
