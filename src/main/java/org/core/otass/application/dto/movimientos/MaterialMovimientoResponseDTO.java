package org.core.otass.application.dto.movimientos;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MaterialMovimientoResponseDTO {
    private String codigo;
    private String nombreMaterial;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal valor;
}
