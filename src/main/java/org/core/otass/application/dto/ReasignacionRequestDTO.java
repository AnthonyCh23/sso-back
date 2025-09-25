package org.core.otass.application.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class ReasignacionRequestDTO {
    private List<Integer> ordenesIds;
    private Integer cuadrillaId;
    private LocalDateTime fechaProgramacion;
    private Boolean esEnvioWssp;
    private String mensajeWssp;
    private String nroCelular;
    
}
