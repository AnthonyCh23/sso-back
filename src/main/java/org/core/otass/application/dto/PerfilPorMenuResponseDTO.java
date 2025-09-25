package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar los menus asociados a un perfil")
public class PerfilPorMenuResponseDTO {
    private Integer menuId;
    private String  nombre;
    private Integer orden;
    private Integer nivel;
    private Integer menuPadreId;
    private Boolean checked;
}
