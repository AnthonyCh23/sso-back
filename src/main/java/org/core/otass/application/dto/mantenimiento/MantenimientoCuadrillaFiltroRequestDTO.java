package org.core.otass.application.dto.mantenimiento;

import lombok.Data;

@Data
public class MantenimientoCuadrillaFiltroRequestDTO {
    private Integer tipoCuandrillaId;
    private Integer epsId;
    private Integer personalId;
    private Integer cuadrillaId;
    private Integer pagina;
    private Integer tamanioPagina;
}
