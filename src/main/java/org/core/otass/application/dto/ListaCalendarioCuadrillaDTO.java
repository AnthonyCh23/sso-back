package org.core.otass.application.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListaCalendarioCuadrillaDTO {
private Integer idCuadrilla;
private String nombreCuadrilla;
private Integer ordenTrabajoId;
private String numeroOrden;
private LocalDateTime fechaProgramacion;
}
