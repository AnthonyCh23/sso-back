package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Schema(description = "DTO para listar los usuarios de acuerdo a los sistemas")
public class ListarUsuariosSistemaDTO {

    private Integer usuarioId;
    private String nombreCompleto;
    private Integer sistemaId;
    private Integer epsId;
}
