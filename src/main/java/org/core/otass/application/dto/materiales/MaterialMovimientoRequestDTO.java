package org.core.otass.application.dto.materiales;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class MaterialMovimientoRequestDTO {
    private Integer materialId;
    private String codigoMaterial;
    private BigDecimal cantidadSalida;
    private BigDecimal precioUnitario;
    private BigDecimal valor;
    private BigDecimal cantidadRequerida;
}
