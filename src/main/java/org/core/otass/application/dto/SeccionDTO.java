package org.core.otass.application.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeccionDTO {
    private Integer id;
    private String nombre;
    private Integer orden;
    private Integer nivel; 
    private Integer seccionNivelId; 
    private Integer tempId; // identificador temporal para la sección
    private Integer seccionNivelTempId; // identificador temporal del padre
    private List<PreguntaDTO> preguntas;
}
