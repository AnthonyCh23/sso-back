package org.core.otass.application.dto.movimientos;

import java.math.BigDecimal;
import java.util.List;

public record KardexResponseDTO(
        List<KardexDTO> movimientos,
        BigDecimal totalDisponible,
        BigDecimal totalEntrada,
        BigDecimal totalSalida
) {}
