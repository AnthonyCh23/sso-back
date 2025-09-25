package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InsertLogAuditoriaSeguridadDTO {
    private String codigoModulo;
    private String codigoAccion;
    private String actividad;
    private String observacion;
    private String valorAnterior;
    private String valorNuevo;
}
