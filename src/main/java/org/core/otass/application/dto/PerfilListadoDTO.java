package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar respuesta de Perfil")
public class PerfilListadoDTO {
    private Integer perfilId;
    private String  nombrePerfil;
    private String  abreviaturaPerfil;
    private String  descripcionPerfil;
    private Integer sistemaId;
    private Boolean estado;
}
