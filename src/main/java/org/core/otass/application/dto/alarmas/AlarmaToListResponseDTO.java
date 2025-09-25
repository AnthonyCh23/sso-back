package org.core.otass.application.dto.alarmas;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlarmaToListResponseDTO {
    private Integer alarmaId;
    private String nombreAlarma;
    private String estado;
    private String tipo;
}
