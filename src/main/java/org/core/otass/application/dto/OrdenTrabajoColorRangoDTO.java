package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.core.otass.application.util.ConversionHora;

public record OrdenTrabajoColorRangoDTO(
    Integer nOrdenTrabajoId,
    String cNroOrden,
    String cReferencia,
    BigDecimal nLatitud,
    BigDecimal nLongitud,
    String gUbicacionReferencia,
    LocalDateTime fechaCreacion,
    Integer difeMinutos,
    String codigoColor,
    ConversionHora conversionHora
) {}
