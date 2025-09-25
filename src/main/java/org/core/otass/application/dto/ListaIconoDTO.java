package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record ListaIconoDTO (
    Integer id,
    Integer epsId,
    String nombre,
    String codigo,
    String link,
    String descripcion,
    Boolean esEliminado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion
) {}
