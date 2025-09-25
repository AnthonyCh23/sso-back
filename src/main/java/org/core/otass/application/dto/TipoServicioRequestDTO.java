package org.core.otass.application.dto;

import lombok.Data;

@Data
public class TipoServicioRequestDTO {
    private Integer epsId;
    private Integer tipoCuadrillaId;
    private Integer formularioId;
    private Integer pagina;
    private Integer tamanioPagina;
}
