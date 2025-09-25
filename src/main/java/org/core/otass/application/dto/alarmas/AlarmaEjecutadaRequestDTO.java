package org.core.otass.application.dto.alarmas;

import lombok.Data;

@Data
public class AlarmaEjecutadaRequestDTO {
    private Integer alarmaEjecutadaId;
    private String codigoEstado;
    private String identificadorEstado;
    private Integer epsId;
    private String accionesCorrectivas;
}
