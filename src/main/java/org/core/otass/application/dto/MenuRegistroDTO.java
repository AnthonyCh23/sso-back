package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO modelo de creacion de Menu")
public class MenuRegistroDTO {
    private Integer menuId;
    private String nombre;
    private String icono;
    private String url;
    private String grupo;
    private Integer orden;
    private Integer epsId;
    private Integer sistemaId;
    private Boolean estado;
    private Boolean esCabecera;
    private Integer menuPadreIdOg;
}
