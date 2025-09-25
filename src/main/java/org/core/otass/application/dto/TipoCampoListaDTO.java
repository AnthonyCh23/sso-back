package org.core.otass.application.dto;

public record TipoCampoListaDTO(
    Integer tipoCampoId,
    String nombreCampo,
    String codigo,
    String descripcion,
    Integer tipoPreguntaId,
    String nombrePregunta
) {}
