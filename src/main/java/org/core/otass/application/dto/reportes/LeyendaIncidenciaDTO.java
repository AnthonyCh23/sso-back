package org.core.otass.application.dto.reportes;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LeyendaIncidenciaDTO {
    private String categoria;
    private String descripcion;
    private String color;
    private List<EstadoIncidenciaDTO> estadoIncidencia;
}
