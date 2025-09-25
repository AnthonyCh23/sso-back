package org.core.otass.application.dto;

import lombok.Data;

@Data
public class UsuariosporSistemaRequestDTO {
    private Integer epsId;
    private Integer sistemaId;
    private Integer usuarioOrigen;
}
