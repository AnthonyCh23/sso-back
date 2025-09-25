package org.core.otass.application.dto.movimientos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record KardexDTO(
        String codigoMaterial,
        String nombreMaterial,
        String unidadMedida,
        LocalDateTime fechaMovimiento,
        String numeroMovimiento,
        String detalleMovimiento,
        BigDecimal cantidadDisponible,
        BigDecimal cantidadEntrada,
        BigDecimal cantidadSalida
) {
    public KardexDTO {
        // Normalizamos valores nulos a BigDecimal.ZERO
        cantidadEntrada = cantidadEntrada != null ? cantidadEntrada : BigDecimal.ZERO;
        cantidadSalida = cantidadSalida != null ? cantidadSalida : BigDecimal.ZERO;
    }
}
