package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SistemaRegistrarDTO {
    private Integer id;
    private String nombre;
    private String descripcion;
    private String codigo;
    private String url;
    private String logo;
    private Integer usuario;
    private Integer orden;
    private Boolean estado;
}
