package org.core.otass.application.dto.materiales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaterialResponseDTO {
    private Integer id;
    private String codigo;
    private String nombre;
}
