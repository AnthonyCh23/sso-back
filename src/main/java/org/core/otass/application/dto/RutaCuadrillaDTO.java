package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RutaCuadrillaDTO(
    Integer UbicacionGpsId,
    Integer DispositivoId,
    Integer CuadrillaId,
    LocalDateTime fechaCreacion,
    BigDecimal latitud,
    BigDecimal longitud
) {}
