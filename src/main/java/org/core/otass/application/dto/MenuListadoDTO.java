package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar menus")
public class MenuListadoDTO {
    private Integer id;
    private Boolean esCabecera;
    private String nombre;
    private String icono;
    private String url;
    private Integer menuPadreId;
    private String grupo;
    private Integer orden;
    private Integer nivel;
    private Boolean estado;
    private Integer epsId;
}
