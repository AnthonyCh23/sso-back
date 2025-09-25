package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdenListadoConCuadrillaDTO {
    private OrdenTrabajoDTO ordenTrabajoDTO;
    private CuadrillaResponseDTO cuadrilla;
}
