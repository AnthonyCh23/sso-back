package org.core.otass.application.dto;

import java.time.LocalDateTime;


public record MaestroEstadoResponseDTO(
    Integer id,
    Integer epsId,
    String nombre,
    String codigo,
    String descripcion,
    String color,
    String sonido,
    Boolean habilitaReasignacion,
    String identificador,
    Boolean esEliminado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion
) {
}