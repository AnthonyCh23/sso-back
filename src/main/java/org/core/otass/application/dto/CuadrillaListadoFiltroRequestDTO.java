package org.core.otass.application.dto;

import lombok.Data;

@Data
public class CuadrillaListadoFiltroRequestDTO {
    private Integer tipoCuandrillaId;
    private Integer epsId;
    private Integer tipoOrdenId;
    private Integer tipoVehiculoId;
    private Integer personalId;
    private Integer cuadrillaId;
    private Integer pagina;
    private Integer tamanioPagina;
}
