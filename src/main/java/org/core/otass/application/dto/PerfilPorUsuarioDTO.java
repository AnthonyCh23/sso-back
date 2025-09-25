package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar los perfiles asociados a un usuario")
public class PerfilPorUsuarioDTO {
    private Integer id;
    private String  nombre;
    private String  abreviatura;
    private String  descripcion;
    private Boolean checked;
}
