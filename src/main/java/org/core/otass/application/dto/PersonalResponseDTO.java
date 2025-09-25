package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PersonalResponseDTO {
    private Integer personalId;
    private String nombreCompleto;
    private String celular;
    private Double porcentajeOrdenesFinalizadas;
}