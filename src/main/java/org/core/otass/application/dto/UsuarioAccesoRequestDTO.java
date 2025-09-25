package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
public class UsuarioAccesoRequestDTO {


    @Schema(example = "nombre")
    private String  nombre;

    @Schema(example = "apellidoPaterno")
    private String  apellidoPaterno;

    @Schema(example = "apellidoMaterno")
    private String  apellidoMaterno;
    
    @Schema(example = "correo")
    private String  correo;

    @Schema(example = "usuario")
    private Integer  usuario;




}
