package org.core.otass.application.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FormularioOrdenTrabajoDTO {
    private Integer idFormulario;
    private Integer idOrdenTrabajo;
    private String tituloFormulario;
    private String versionFormulario;
    private LocalDateTime fechaCreacion;
    private Integer estadoFormulario;
}
