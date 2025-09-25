package org.core.otass.application.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class PreguntaDTO {
    private Integer id;
    private String nombre;
    private Boolean obligatorio;
    private Integer tipoPreguntaId;
    private Integer tipoCampoId;
    private Integer preguntaParentId; // para preguntas condicionadas
    private String valorCondicion;    // valor que activa la pregunta (opcional)
    private Integer orden;
    private List<AlternativaDTO> alternativas;
    private String categoria;   // Categoría de la pregunta (opcional)
}
