package org.core.otass.application.dto;

public record MiembroCuadrillaDTO(
    Integer idPersonal,
    String nombreCompleto,
    String telefono,
    String correo,
    Boolean esResponsable
) {}
