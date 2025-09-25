package org.core.otass.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdenTrabajoConHistorialDTO {
    private OrdenTrabajoDTO ordenTrabajoDTO;
    private List<HistorialEstadoOrdenResponseDTO> listaHistorial;
}
