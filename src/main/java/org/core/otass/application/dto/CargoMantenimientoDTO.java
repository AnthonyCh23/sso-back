package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CargoMantenimientoDTO {
    private Integer id;
    private String nombre;
    private String codigo;
    private String descripcion;
    private Double costohh;
    private Boolean eliminado;
    private Integer epsId;
}
