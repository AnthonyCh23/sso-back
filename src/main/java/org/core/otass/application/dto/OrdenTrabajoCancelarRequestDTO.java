package org.core.otass.application.dto;

import lombok.Data;

@Data
public class OrdenTrabajoCancelarRequestDTO {
    private Integer epsId;
    private Integer ordenTrabajoId;
    private Integer motivoCancelacionId;
    private String motivoCancelacion;
    private Integer usuarioCreacionId;
    
}
