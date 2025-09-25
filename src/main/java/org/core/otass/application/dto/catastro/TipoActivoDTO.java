package org.core.otass.application.dto.catastro;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoActivoDTO {

    private Integer id;              // nTipoActivoId
    private String nombre;          // cNombre
    private String codigo;          // cCodigo
    private String descripcion;     // cDescripcion
}