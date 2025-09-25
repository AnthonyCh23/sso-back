package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record AuditoriaDatosDTO(
    Integer idAuditoria,
    String accion,
    String modulo,
    String actividad,
    LocalDateTime fechaCreacion,
    String usuarioRegistra,
    String ip,
    String imei,
    String navegador,
    String valorAnterior,
    String valorNuevo,
    String observacion
) {}
