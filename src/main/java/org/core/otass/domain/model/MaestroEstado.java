package org.core.otass.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MaestroEstado {
    private Integer maestroEstadoId;
    private String nombre;
    private String codigo;
    private String descripcion;
    private String color;
    private Boolean esEliminado;
}
