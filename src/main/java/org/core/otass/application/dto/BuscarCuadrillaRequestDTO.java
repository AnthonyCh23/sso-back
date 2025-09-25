package org.core.otass.application.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BuscarCuadrillaRequestDTO {
    private String nombreCuadrilla;
    private Integer epsId;
    private String correoEncargado;
}
