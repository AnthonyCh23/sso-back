package org.core.otass.application.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FormularioDTO {
    private Integer id;
    private Integer epsId;
    private String titulo;
    private String descripcion;
    private String version;
    private Integer tipoVista; // 1: Formulario, 2: Encuesta
    private List<SeccionDTO> secciones;
}
