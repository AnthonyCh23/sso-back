package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar respuesta de Usuario")
public class ObtenerCodigoListadoDTO {
    private Integer usuarioId;
    private String  nombresCompletos;
    private String codigoRecuperacion;
    private Integer epsId;
}
