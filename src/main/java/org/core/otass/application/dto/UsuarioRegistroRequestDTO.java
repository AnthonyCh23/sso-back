package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
public class UsuarioRegistroRequestDTO {

    @Schema(example = "area")
    private Integer  area;
    
    @Schema(example = "epsId")
    private Integer  epsId;

    @Schema(example = "usuarioReg")
    private Integer  usuarioReg;

    @Schema(example = "nombre")
    private String  nombre;

     @Schema(example = "dni")
    private String  dni;
    
    @Schema(example = "correo")
    private String  correo;

    @Schema(example = "contrasenia")
    private String  contrasenia;

    @Schema(example = "accesoMobil")
    private Boolean  accesoMobil;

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
