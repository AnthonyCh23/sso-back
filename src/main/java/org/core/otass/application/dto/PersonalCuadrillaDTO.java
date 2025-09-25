package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalCuadrillaDTO {
    private Integer id;
    private Integer personalId;
    private Integer estadoPersonalId;
    private Boolean esEliminado = false;
    private String nroTelefono;
    private String cargo;
}
