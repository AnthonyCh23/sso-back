package org.core.otass.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EpsCreateDTO(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 255, message = "El nombre no puede exceder 255 caracteres")
    String nombre,

    @NotBlank(message = "El código es obligatorio")
    @Size(min = 4, max = 4, message = "El código debe tener exactamente 4 caracteres")
    String codigo,

    @Size(max = 20, message = "La sigla no puede exceder 20 caracteres")
    String sigla,

    @Size(max = 50, message = "El logo no puede exceder 50 caracteres")
    String logo,
    
    @NotNull(message = "El ID del usuario que registra es obligatorio")
    Integer usuarioRegistraId
) {}
