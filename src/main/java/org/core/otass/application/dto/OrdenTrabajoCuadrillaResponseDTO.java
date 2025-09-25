package org.core.otass.application.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdenTrabajoCuadrillaResponseDTO {
    private Integer ordenTrabajoId;
    private Integer cuadrillaId;
    private String informacionComplementaria;
    private Boolean esEnvioWssp;
    private String nroCelular;
    private Integer formatoId;
    private String mensajeWssp;
    private LocalDateTime fechaProgramada;
}
