package org.core.otass.application.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LogAuditoriaSeguridadResponseDTO {
    private Integer idAuditoria;
    private String accion;
    private String modulo;
    private String actividad;
    private LocalDateTime fechaCreacion;
    private String usuarioRegistra;
    private String ip;
    private String imei;
    private String navegador;
    private String observacion;
    private String valorAnterior;
    private String valorNuevo;
}