package org.core.otass.application.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdjuntoOrdenTrabajoCuadrillaResponseDTO {
    private Integer ordenTrabajoId;
    private Integer cuadrillaId;

    @JsonProperty("imagenesBase64")
    private List<ArchivoAdjuntoResponseDTO> archivosAdjuntos;
    
}
