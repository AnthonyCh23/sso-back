package org.core.otass.domain.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Eps {
    private Integer id;
    private String nombre;
    private String codigo;
    private String sigla;
    private String logo;
    private Integer usuarioRegistraId;
    private Integer usuarioModificaId;
    private Boolean esEliminado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;

    public Eps(Integer id, String nombre, String codigo, String sigla, String logo,
               Integer usuarioRegistraId, Integer usuarioModificaId, Boolean esEliminado,
               LocalDateTime fechaCreacion, LocalDateTime fechaModificacion) {
        this.id = id;
        this.nombre = nombre;
        this.codigo = codigo;
        this.sigla = sigla;
        this.logo = logo;
        this.usuarioRegistraId = usuarioRegistraId;
        this.usuarioModificaId = usuarioModificaId;
        this.esEliminado = esEliminado;
        this.fechaCreacion = fechaCreacion;
        this.fechaModificacion = fechaModificacion;
    }
}