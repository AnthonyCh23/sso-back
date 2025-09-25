package org.core.otass.application.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RespuestaPreguntaDTO {
    private Integer idPregunta;
    private List<AlternativaRespuestaDTO> alternativas;
    private Integer idCuadrilla;
    private String valor;       // texto, número, url de archivo, etc.
     private List<MultipartFile> adjuntos;

}
