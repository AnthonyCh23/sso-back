package org.core.otass.application.dto;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailRequestDTO {
    private Integer epsId;
    private Integer tipoMensajeId;
    private String from;
    private List<String> to;
    private List<String> cc;
    private String codigoPlantilla;
    private Map<String, Object> variablesPlantilla;
    private List<MultipartFile> adjuntos;
    private String asuntoPersonalizado;
}
