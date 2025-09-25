package org.core.otass.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdenTipo {
    
    private Integer id;
    private Integer epsId;
    private String nombre;
    private String codigo;
    private String descripcion;
    private String color;
    private String icono;
    private String identificador;
    private Boolean esEliminado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;
}
