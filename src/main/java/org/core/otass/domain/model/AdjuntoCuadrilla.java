package org.core.otass.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdjuntoCuadrilla {
    private Integer id;
    private Integer cuadrillaId;
    private String formato;
    private String nombreArchivo;
}
