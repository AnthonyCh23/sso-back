package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar respuesta de Eps por Usuario")
public class EpsPorUsuarioListadoDTO {

    private String  nombre;
    private Integer epsId; 
    private String  logo;
    private String  logoMini;
    private String  imagen;
    private String  paleta;
}

