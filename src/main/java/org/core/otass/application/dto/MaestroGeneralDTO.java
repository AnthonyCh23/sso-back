package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record MaestroGeneralDTO(
    Integer id,
    Integer epsId,
    Integer item,
    String codigo,
    String valor,
    String valor2,
    String descripcion,
    String tipoDato,
    String grupo,
    Boolean esEliminado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion,
    Integer usuarioRegistraId,
    Integer usuarioModificaId
) {}