package org.core.otass.application.dto.ordenes;

import lombok.Data;

@Data
public class OrdenTrabajoCerrarAppRequestDTO {
    private Integer epsId;
    private Integer ordenTrabajoId;
    private Integer usuarioCreacionId;
    private String comentarioCierre;
    private Boolean tieneFirma;
    private String codigoEstado;
}
