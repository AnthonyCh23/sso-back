package org.core.otass.domain.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MaestroTipo implements Serializable {
    private Integer id;
    private Integer epsId;
    private String nombre;
    private String codigo;
    private String identificador;
    private String descripcion;
    private String icono;
    private Boolean esEliminado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;
    
}
