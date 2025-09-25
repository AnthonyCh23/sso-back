package org.core.otass.application.dto.valorizacion;

import java.util.List;

import lombok.Data;

@Data
public class ValoracionesDetalleResponseDTO {
    
    private Integer ordenTrabajoId;
    private List<DetalleDTO> detalle;
    private Boolean cerrado;
}
