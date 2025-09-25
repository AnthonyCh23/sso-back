package org.core.otass.application.dto.almacen;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlmacenSelectorDTO {
    private Integer id;
    private String nombre;
    private Integer encargadoId;
    private String nombreEncargado;
    
}
