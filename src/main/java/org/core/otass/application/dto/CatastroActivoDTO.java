package org.core.otass.application.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CatastroActivoDTO {
    private Integer id;
    private String codigo;
    private String clase;
    private String ubigeo;
    private Double latitud;
    private Double longitud;
    private String direccion;
    private String referencia;
    private String sectorOperacional;
}
