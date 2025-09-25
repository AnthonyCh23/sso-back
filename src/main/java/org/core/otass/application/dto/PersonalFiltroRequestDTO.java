package org.core.otass.application.dto;

import lombok.Data;

@Data
public class PersonalFiltroRequestDTO {
    private Integer epsId;
    private Boolean esResponsable;
    private Integer idCuadrilla;
    private String correo;
}