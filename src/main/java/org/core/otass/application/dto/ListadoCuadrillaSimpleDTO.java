package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record ListadoCuadrillaSimpleDTO(
    Integer idCuadrilla,
    String cuadrilla,
    String encargado,
    String tipoCuadrilla,
    String color,
    String rgbColor,
    String icono,
    String tipoMovilidad,
    LocalDateTime fechaCreacion){}
