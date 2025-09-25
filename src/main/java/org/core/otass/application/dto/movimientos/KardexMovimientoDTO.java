package org.core.otass.application.dto.movimientos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record KardexMovimientoDTO(
        Integer materialId,
        Integer almacenId,
        String codigoMaterial,
        String nombreMaterial,
        String unidadMedida,
        LocalDateTime fechaMovimiento,
        String numeroMovimiento,
        String detalleMovimiento,
        BigDecimal cantidadEntrada,   // null si no aplica
        BigDecimal cantidadSalida     // null si no aplica
) {
    public KardexMovimientoDTO {
        cantidadEntrada = cantidadEntrada != null ? cantidadEntrada : BigDecimal.ZERO;
        cantidadSalida  = cantidadSalida  != null ? cantidadSalida  : BigDecimal.ZERO;
    }
}
