package org.core.otass.application.dto.ubicacion;

import java.util.List;

import lombok.Data;

@Data
public class UbicacionesGpsRequestDTO {
    private Integer cuadrillaId;
    private List<UbicacionDTO> ubicaciones;
}