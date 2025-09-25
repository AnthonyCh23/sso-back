package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar el nombre usuario")
public class UsuarioActualizarDTO {
  private String  nombreUsuario;
  private String message;
  private boolean success;
}
