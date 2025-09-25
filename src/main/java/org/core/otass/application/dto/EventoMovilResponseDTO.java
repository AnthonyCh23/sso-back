package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventoMovilResponseDTO {
    private Integer id;
    private String  nombre;
    private String  codigo;
    private String  descripcion;
    private Boolean checked;
}