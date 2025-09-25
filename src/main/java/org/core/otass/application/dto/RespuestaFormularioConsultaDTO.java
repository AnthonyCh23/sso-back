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
public class RespuestaFormularioConsultaDTO {
    private Integer idPregunta;
    private List<RespuestaAlternativaConsultaDTO> alternativas;
    private String valor;
    private List<AdjuntoRespuestaPreguntasDTO> adjuntos;
}
