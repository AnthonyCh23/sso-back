package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Enviar codigo de verificacion")
public class EnviarReinicioContraseniaRequestDTO {
    @NotNull(message = "El codigo del usuario es obligatorio")
    @Schema(example = "1")
    private int codigo;
    @NotNull(message = "El email del usuario es obligatorio")
    @Schema(example = "email usuario")
    private String correo;
    
    @NotNull(message = "La contraseña es obligatorio")
    @Schema(example = "admin123@@")
    private String contrasenia;
    @NotNull(message = "El nombre es obligatorio")
    @Schema(example = "admin")
    private String nombre;
}
