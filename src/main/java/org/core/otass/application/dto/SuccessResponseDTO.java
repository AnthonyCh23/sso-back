package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
public class SuccessResponseDTO<T> {
    private OffsetDateTime timestamp;
    private int status;
    private String message;
    private T response;
}