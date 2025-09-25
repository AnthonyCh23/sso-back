package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UbigeoDetalleDTO {
    private String codigoUbigeoCompleto;
    private String nombreDistrito;
    private Integer idDistrito;
    private String nombreProvincia;
    private Integer idProvincia;
    private String nombreDepartamento;
    private Integer idDepartamento;
}
