package org.core.otass.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Icono {
    private Integer id;
    private Integer epsId;
    private String nombre;
    private String codigo;
    private String link;
    private String descripcion;
    private Boolean esEliminado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;
}
