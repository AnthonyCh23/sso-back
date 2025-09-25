package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar los roles asociados a un usuario")
public class RolPorUsuarioResponseDTO {
    private Integer id;
    private String nombre;
    private String abreviatura;
    private Boolean checked;
    private Boolean activo;
    private Integer usuarioId;
    private String descripcion;
    private Integer sistemaId;
}
