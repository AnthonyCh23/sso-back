package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO request modelo para asociacion de menus a un perfil")
public class PerfilPorMenuRequestDTO {
    private Integer perfilId;
    private Integer sistemaId;
    private Integer menuId;
    private Integer usuarioId;
    private Boolean isEmpty;
}
