package org.core.otass.application.dto;

import lombok.Data;

@Data
public class OrdenTrabajoCerrarRequestDTO {
    
    private Integer epsId;
    private Integer ordenTrabajoId;
    private Integer usuarioCreacionId;
}
