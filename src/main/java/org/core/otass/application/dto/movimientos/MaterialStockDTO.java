package org.core.otass.application.dto.movimientos;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor
public class MaterialStockDTO {
    private String codigo;
    private String nombre;
    private int stockActual;
    private BigDecimal cantidadRequerida;
}
