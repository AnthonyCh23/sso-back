package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UsuarioEditarRequestDTO {

    @Schema(example = "usuarioId")
    private Integer  usuarioId;

    @Schema(example = "nombreUsuarioIni")
    private String  nombreUsuarioIni;

    @Schema(example = "usuarioMod")
    private Integer  usuarioMod;

    @Schema(example = "nombre")
    private String  nombre;

    @Schema(example = "correo")
    private String  correo;

    @Schema(example = "estado")
    private Boolean  estado;

    @Schema(example = "apellidoPaterno")
    private String  apellidoPaterno;

    @Schema(example = "apellidoMaterno")
    private String  apellidoMaterno;

    @Schema(example = "urlValidacion")
    private String  urlValidacion;

    @Schema(example = "empresaNombre")
    private String  empresaNombre;

    @Schema(example = "colorEmpresa")
    private String  colorEmpresa;

    @Schema(example = "empresaImagen")
    private String  empresaImagen;

    private Integer cuadrillaId;
}
