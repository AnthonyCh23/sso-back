package org.core.otass.application.dto.alarmas;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlarmaToVerResponseDTO {
    private Integer alarmaId;
    private String nombre;
    private String descripcion;
    private String accionesCorrectivas;
    private Integer tipoAlarmaId;
    private Integer eventoId;
    private Boolean estado;
}
