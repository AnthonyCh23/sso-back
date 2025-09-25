package org.core.otass.application.dto.reportes;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EstadoIncidenciaDTO {
    String horaRango;
    String colorIncidencia;
    String descripcionIncidencia;
}
