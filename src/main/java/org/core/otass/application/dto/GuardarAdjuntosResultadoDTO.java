package org.core.otass.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GuardarAdjuntosResultadoDTO {
    private int subidos;
    private int omitidos;
    private List<String> archivosOmitidos;
    
}
