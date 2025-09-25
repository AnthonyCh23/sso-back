package org.core.otass.application.dto.alarmas;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlarmaToListarCuadrillaResponseDTO {
    private Integer cuadrillaId;
    private String nombreCuadrilla;
    private String tipoCuadrilla;
    private String nombreEncargado;
    private String color;
    private String rgbColor;
    private String icono;
    private long alarmasActivas;
}
