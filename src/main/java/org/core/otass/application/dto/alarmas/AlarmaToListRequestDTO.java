package org.core.otass.application.dto.alarmas;

import lombok.Data;

@Data
public class AlarmaToListRequestDTO {
    private Integer epsId;
    private Integer tipoAlarmaId;
    private Integer estadoId;
    private Integer  pagina;
    private Integer  tamanioPagina;
}
