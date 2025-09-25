package org.core.otass.application.dto;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class CatastroAccesorioDTO {
    private String accesorio;

    @JsonProperty("cod_accesorio")
    private String codAccesorio;

    private String direccion;

    private String referencia;

    @JsonProperty("coordenada_x")
    private String coordenadaX;

    @JsonProperty("coordenada_y")
    private String coordenadaY;

    private String sector;

    private String ubigeo;
}