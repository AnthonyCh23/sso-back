package org.core.otass.application.dto.catastro;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatalogoValoresDTO {
   private Integer id;                // nTipoActivoId (Ej: ID del grupo "Material")
    private String nombre;            // cNombre       (Ej: "Material")
    private String codigo;            // cCodigo       (Ej: "MAT01")
    private String descripcion;       // cDescripcion  (Ej: "Tipos de material")

    // Subtipos que pertenecen a este catálogo
    private List<ValorMaterialDTO> valoresMaterial;
}
