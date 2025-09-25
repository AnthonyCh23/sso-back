package org.core.otass.application.dto.alarmas;

import lombok.Data;

@Data
public class AlarmaToCreateRequestDTO {
    private String nombreAlarma;
    private String descripcion;
    private String accionesCorrectivas;
    private Integer tipoAlarmaId;
    private Integer eventoId;
    private Integer epsId;
}
