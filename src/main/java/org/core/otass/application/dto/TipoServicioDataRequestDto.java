package org.core.otass.application.dto;

import lombok.Data;

@Data
public class TipoServicioDataRequestDto {
    private Integer id; // Si viene con valor, actualiza; si es null, crea
    private String nombre;
    private String descripcion;
    private String formato;
    private Integer epsId;
    private Integer tipoCuadrillaId;
    private Integer idFormulario;
}
