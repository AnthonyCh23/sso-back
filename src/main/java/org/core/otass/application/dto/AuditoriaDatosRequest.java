package org.core.otass.application.dto;

import lombok.Data;

@Data
public class AuditoriaDatosRequest {
    private String moduloCodigo;
    private String accionCodigo;
    private String actividad;
    private String observacion;
    private String valorNuevo;
    private String valorAnterior;
}
