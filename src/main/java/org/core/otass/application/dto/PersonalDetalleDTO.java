package org.core.otass.application.dto;

import lombok.Data;

@Data
public class PersonalDetalleDTO {
    private Integer personalId;
    private Integer epsId;
    private String nombreEps;
    private Integer cargoId;
    private String nombreCargo;
    private String primerNombre;
    private String segundoNombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String sexo;
    private Integer tipoDocumentoId;
    private String descripcionTipoDocumento;
    private String numeroDocumento;
    private String foto;
    private String numeroTelefono;
    private Boolean esResponsableCuadrilla;
    private String correoNotificacion;
    private Boolean esEliminado;
    private String areaJerarquica;
}
