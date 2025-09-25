package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "DTO para listar los usuarios por empresa")
public class UsuarioRequestDTO {
    
    @NotNull(message = "La empresa es importante para la consulta")
    @Schema(example = "1")
    private Integer epsId;

    @Schema(example = "usuarioNombre")
    private String  usuarioNombre;
    
    @Schema(example = "nombre")
    private String  nombre;

    @Schema(example = "apellidoPaterno")
    private String  apellidoPaterno;
   

    @Schema(example = "apellidoMaterno")
    private String  apellidoMaterno;

    
    @Schema(example = "correo")
    private String  correo;

    @Schema(example = "estado")
    private Boolean  estado;

    private Integer paginaActual;
    private Integer itemsPorPagina;
}