package org.core.otass.application.dto;

import java.util.List;

public record ListadoCuadrillaDTO(
    Integer idCuadrilla,
    String cuadrilla,
    String encargado,
    String tipoCuadrilla,
    String color,
    String rgbColor,
    String icono,
    String tipoMovilidad,
    List<OrdenRutaDTO> ordenes
) {}
