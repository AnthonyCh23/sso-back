package org.core.otass.application.dto;
import java.time.LocalDateTime;

public record EventoResponseDTO(
    Integer id,
    Integer epsId,
    String nombre,
    String codigo,
    String descripcion,
    String identificador,
    Integer maestroTipoId,
    Boolean habilitaCambioEstado,
    Boolean esEliminado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion
) {}
