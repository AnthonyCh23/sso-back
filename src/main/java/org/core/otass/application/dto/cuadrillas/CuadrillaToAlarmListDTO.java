package org.core.otass.application.dto.cuadrillas;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CuadrillaToAlarmListDTO {
    private Integer cuadrillaId;
    private String nombreCuadrilla;
    private String tipoOrden;
    private String tipoCuadrilla;
    private String nombreEncargado;
    private String icono;
    private String color;
    private String rgbColor;
}
