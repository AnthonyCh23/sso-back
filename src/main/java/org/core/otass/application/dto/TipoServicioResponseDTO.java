package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record TipoServicioResponseDTO(
    Integer id,
    Integer epsId,
    String nombre,
    String codigo,
    String descripcion,
    Integer tipoCuadrillaId,
    String formato,
    String formatoNombre,
    Integer formularioId,
    Boolean esEliminado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion
) {}