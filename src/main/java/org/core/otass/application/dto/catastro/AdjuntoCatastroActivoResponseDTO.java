package org.core.otass.application.dto.catastro;

import java.util.List;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdjuntoCatastroActivoResponseDTO {
    private Integer catastroId;
    private Integer activoId;
    private String nroCatastro;

    @JsonProperty("imagenesBase64")
    private List<ArchivoAdjuntoResponseDTO> archivosAdjuntos;
    
    
}
