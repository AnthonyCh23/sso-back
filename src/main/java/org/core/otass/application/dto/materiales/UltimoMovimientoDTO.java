package org.core.otass.application.dto.materiales;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UltimoMovimientoDTO {
    private Integer materialId;
    private String nombre;
    private String unidadMedida;
    private BigDecimal cantidadSalida;
    private BigDecimal precioUnitario;
    private BigDecimal valor;
    private BigDecimal cantidadRequerida;
}
