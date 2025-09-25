package org.core.otass.application.dto;
import java.time.LocalDateTime;

public record PlacaResponseDTO(
    Integer id,
    Integer epsId,
    String codigo,
    Integer tipoVehiculoId,
    Boolean esEliminado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion
) {}
