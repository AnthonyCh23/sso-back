package org.core.otass.application.dto.catastro;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaseCatalogoDTO {
    private Integer id;             
    private String nombre;         
    private String codigo;          
    private String descripcion;   
}
