package org.core.otass.application.dto;

import lombok.Data;

@Data
public class ValoracionOrdenDTO {
    private Long idOrden;
    private String numeroOrden;
    private String tipoOrden;
    private String direccion;
    private String area;
    private Double recursosHumanos;
    private Double maquinaria;
    private Double materiales;
    private Double total;
    // Agrega otros campos según lo que necesite tu informe
}
