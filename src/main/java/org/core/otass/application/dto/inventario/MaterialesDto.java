package org.core.otass.application.dto.inventario;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MaterialesDto {
    private String codigoMaterial;
    private String nombreMaterial;
    private String unidadMedida;
    private Integer stockMinimo;
    
}
