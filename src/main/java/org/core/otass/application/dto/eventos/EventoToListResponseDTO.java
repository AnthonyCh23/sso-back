package org.core.otass.application.dto.eventos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EventoToListResponseDTO {
    private Integer eventoId;
    private String nombre;
    private Integer tipoAlarmaId;
}
