package org.core.otass.application.dto;


public record CuadrillaOrdenDTO(
    Integer IdCuadrilla,
    String Cuadrilla,
    String Encargado,
    String TipoCuadrilla,
    String Color,
    String RgbColor,
    String Icono,
    String Link
) {}
