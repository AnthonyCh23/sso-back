package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListarMantenimientoCuadrillaDTO {
    private Integer idCuadrilla;
    private String cuadrilla;
    private String encargado;
    private String tipoCuadrilla;
    private String color;
    private String rgbColor;
    private String icono;
    private LocalDateTime fechaCreacion;
}
