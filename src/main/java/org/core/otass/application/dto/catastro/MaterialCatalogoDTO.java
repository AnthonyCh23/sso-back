package org.core.otass.application.dto.catastro;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaterialCatalogoDTO {
    private Integer id;             
    private String nombre;         
    private String codigo;        
    private String descripcion;
    private List<ClaseCatalogoDTO> clases;    
}
