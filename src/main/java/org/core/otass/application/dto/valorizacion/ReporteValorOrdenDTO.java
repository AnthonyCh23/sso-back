package org.core.otass.application.dto.valorizacion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReporteValorOrdenDTO {
    private Integer valoracionId;
    private String nroOrden;
    private String tipoOrden;
    private String direccion;
    private String areaEncargado;
    private Double recursosHumanos;
    private Double maquinaria;
    private Double materiales;
    private Double total;
}