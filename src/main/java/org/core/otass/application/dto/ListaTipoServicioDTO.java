package org.core.otass.application.dto;

public record ListaTipoServicioDTO(
    Integer id,
    String tipoServicio,
    String descripcion,
    String tipoCuadrilla,
    String formato,
    Integer formulario,
    String codigo
) {}
