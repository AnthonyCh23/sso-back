package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para asociar perfiles a un usuario")
public class PerfilPorUsuarioRequestDTO {
    private Integer epsId;
    private Integer perfilId;
    private Integer usuarioId;
    private Integer usuarioRegistroId;
    private Integer sistemaId;
}