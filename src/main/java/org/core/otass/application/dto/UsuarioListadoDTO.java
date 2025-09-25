package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar respuesta de Usuario")
public class UsuarioListadoDTO {

    private Integer usuarioId;
    private String  nombresCompletos;
    private Integer epsId;
    private Integer departamentoId;  
    private String  email;
    private Boolean accesoMobil;
    private String  nombreUsuario;
    private String  nombre; 
    private String  apellidoPaterno;
    private String  apellidoMaterno;
    private Integer cuadrillaId;
    private Boolean estado;
}
