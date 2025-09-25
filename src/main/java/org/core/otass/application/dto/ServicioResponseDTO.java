package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record ServicioResponseDTO(
    Integer id,
    Integer tipoServicioId,
    Integer modoServicioId,
    String modoServicioNombre,
    String nombre,
    String codigo,
    String descripcion,
    Boolean esEliminado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion
) {}