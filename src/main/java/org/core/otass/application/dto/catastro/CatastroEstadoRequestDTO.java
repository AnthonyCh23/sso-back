package org.core.otass.application.dto.catastro;

import lombok.Data;

@Data
public class CatastroEstadoRequestDTO {
    private Integer epsId;
    private String codigoEstado;
    private Integer catastroId;
    private String codigoCatastro;

}
