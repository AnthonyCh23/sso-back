package org.core.otass.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MenuJerarquiaDTO {
    private Integer id;
    private String nombre;
    private String icono;
    private String url;
    private Integer menuPadreId;
    private Integer orden;
    private Integer nivel;
    private Boolean estado;
    private List<MenuJerarquiaDTO> submenus;
    // Getters and Setters
}
