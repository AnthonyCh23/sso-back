package org.core.otass.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Personal {
    private Integer id;
    private Integer epsId;
    private Integer tipoCuadrillaId;
    private Integer cargoId;
    private String primerNombre;
    private String segundoNombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String sexo;
    private String nroDocumento;
    private String foto;
    private String nroTelefono;
    private Boolean esResponsableCuadrilla;
    private Boolean esEliminado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;
}
