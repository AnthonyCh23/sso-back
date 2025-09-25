package org.core.otass.application.dto;

import lombok.Data;

@Data
public class PersonalRequestDTO {
    private Integer epsId;
    private Integer tipoCuadrillaId; // opcional, recuerda que en el futuro se eliminará
    private Integer cargoId;
    private String primerNombre;
    private String segundoNombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String sexo;
    private String numeroDocumento;
    private String foto;
    private String numeroTelefono;
    private Boolean esResponsableCuadrilla;
    private String correoNotificacion;
}
