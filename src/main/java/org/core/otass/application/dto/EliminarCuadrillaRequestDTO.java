package org.core.otass.application.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EliminarCuadrillaRequestDTO {
    private Integer cuadrillaId;
    private Integer epsId;
    private Integer usuarioModificaId;
}
