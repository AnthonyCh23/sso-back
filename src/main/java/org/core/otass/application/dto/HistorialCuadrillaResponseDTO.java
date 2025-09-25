package org.core.otass.application.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistorialCuadrillaResponseDTO {
    private Integer id;
    private Integer personalId;
    private String nombrePersona;
    private Integer cuadrillaId;
    private String nombreCuarilla;
    private Boolean esEncargado = false;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaEliminacion;
    private String rol;
    
}
