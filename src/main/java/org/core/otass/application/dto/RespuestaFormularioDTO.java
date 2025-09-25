package org.core.otass.application.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RespuestaFormularioDTO {
    private Integer idOrdenTrabajo;
    private Integer idFormulario;
    private Integer estadoFormulario;
    private List<RespuestaPreguntaDTO> respuestas;
}
