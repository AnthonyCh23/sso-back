package org.core.otass.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaFormularioRespuestaDTO {
    private Integer idOrdenTrabajo;
    private Integer idFormulario;
    private Integer estadoFormulario;
    private List<RespuestaFormularioConsultaDTO> respuestas;
}
