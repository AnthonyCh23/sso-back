package org.core.otass.application.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReporteGeneradoDTO {
    private byte[] contenido;
    private String nombreArchivo;
}
