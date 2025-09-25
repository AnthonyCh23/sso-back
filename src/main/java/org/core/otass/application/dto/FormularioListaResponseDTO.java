package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record FormularioListaResponseDTO(
    Integer idFormulario,
    String formTitulo,
    String formVersion,
    LocalDateTime fechaCreacion,
    String usuarioCreador,
    Long cantAsignada,
    String codigo,
    Boolean estadoFormulario
) {}
