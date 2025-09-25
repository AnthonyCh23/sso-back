package org.core.otass.application.dto;

import java.util.List;

import org.core.otass.application.dto.eventos.CuadrillaEventoResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdenTrabajoMovilDTO {
    private Integer nOrdenTrabajoId;
    private String cNroOrden;
    private Integer nEstadoOrdenTrabajoId;
    private String estadoOrdenTrabajoDescripcion;
    private String estadoOrdenTrabajoColor;
    private String direccion;
    private String referencia;
    private List<CuadrillaEventoResponseDTO> eventos;
    
    public OrdenTrabajoMovilDTO(Integer nOrdenTrabajoId, String cNroOrden, Integer nEstadoOrdenTrabajoId,
            String estadoOrdenTrabajoDescripcion, String estadoOrdenTrabajoColor, String direccion, String referencia) {
        this.nOrdenTrabajoId = nOrdenTrabajoId;
        this.cNroOrden = cNroOrden;
        this.nEstadoOrdenTrabajoId = nEstadoOrdenTrabajoId;
        this.estadoOrdenTrabajoDescripcion = estadoOrdenTrabajoDescripcion;
        this.estadoOrdenTrabajoColor = estadoOrdenTrabajoColor;
        this.direccion = direccion;
        this.referencia = referencia;
    }

    
}
