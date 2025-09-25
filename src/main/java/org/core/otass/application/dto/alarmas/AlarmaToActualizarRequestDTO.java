package org.core.otass.application.dto.alarmas;

import lombok.Data;

@Data
public class AlarmaToActualizarRequestDTO {
    private Integer alarmaId;
    private String nombreAlarma;
    private String descripcion;
    private String accionesCorrectivas;
    private Integer tipoAlarmaId;
    private Integer eventoId;
    private Boolean estado;
    private Integer epsId;
}
