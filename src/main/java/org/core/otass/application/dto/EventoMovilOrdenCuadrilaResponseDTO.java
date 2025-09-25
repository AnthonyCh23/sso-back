package org.core.otass.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class EventoMovilOrdenCuadrilaResponseDTO {
    private Integer cuadrillaId;
    private String cuadrillaNombre;
    private List<OrdenTrabajoMovilDTO> ordenes;
}
