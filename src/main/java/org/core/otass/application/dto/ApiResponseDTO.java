package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record ApiResponseDTO<T>(
    LocalDateTime timestamp,
    int status,
    String mensaje,
    T response
) {}