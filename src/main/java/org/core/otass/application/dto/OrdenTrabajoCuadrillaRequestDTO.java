package org.core.otass.application.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class OrdenTrabajoCuadrillaRequestDTO {
    private Integer epsId;
    private String numeroOrden;
    private Integer ordenTrabajoId;
    private Integer cuadrillaId;
    private Boolean esEliminado;
    private String informacionComplementaria;
    private Boolean esEnvioWssp;
    private String nroCelular;
    private Integer formatoId;
    private String mensajeWssp;
    private Integer usuarioCreacionId;
    private LocalDateTime fechaProgramacion;
    private Integer idPrioridad;
    private List<OrdenTrabajoMasivoDTO> ordenesTrabajo;
}
