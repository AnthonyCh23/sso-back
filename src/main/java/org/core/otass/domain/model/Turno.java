package org.core.otass.domain.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Turno {
    private Integer id;
    private Integer epsId;
    private String nombre;
    private String codigo;
    private String horaInicio;
    private String horaFin;
    private Boolean esEliminado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;
}
