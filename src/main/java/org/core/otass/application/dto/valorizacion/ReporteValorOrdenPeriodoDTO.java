package org.core.otass.application.dto.valorizacion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReporteValorOrdenPeriodoDTO {
    private String categoria;
    private String periodo;
    private String categoriaDescripcion;
    private Long numOrdenes;
    private Double valorTotal;

    public ReporteValorOrdenPeriodoDTO(Long numOrdenes, Double valorTotal){
        this.numOrdenes = numOrdenes;
        this.valorTotal = valorTotal;
    }
}
