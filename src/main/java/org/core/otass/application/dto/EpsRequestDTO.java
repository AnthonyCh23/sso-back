package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EpsRequestDTO {
    private Integer id;
    private String nombre;
    private String codigo;
    private String siglas;
    private String logo;
    private String logoMini;
    private String imagen;
    private Boolean esEliminado;
    private Integer usuarioId;
    private String representante;
    private String direccionFiscal;
    private String direccionComercial;
    private String telefono;
    private String website;
    private String email;
    private String paleta;
    private Integer paginaActual;
    private Integer itemsPorPagina;
}