package org.core.otass.application.dto.reportes;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CategoriaIncidenciaDTO {

    private Integer id;
    private String nombre;
    private String codigo;
    private String iconoNombre;
    private Integer iconoId;
    private String nomColor;
    private String colorRgb;
}
