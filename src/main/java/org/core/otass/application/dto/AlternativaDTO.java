package org.core.otass.application.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class AlternativaDTO {
    private Integer id;
    private String etiqueta;
    private String nombre;
    private Boolean obligatorio;
    private Boolean habilitaInput;
    private Boolean habilitaOtraAlternativa;
    private Integer tipoCampoId;
    private Boolean esOtro;
    private Integer alternativaParentId;
    private Integer orden;
    private Integer longitudMin;
    private Integer longitudMax;
    private Boolean activaOtro;
    private String ayuda;

    }
