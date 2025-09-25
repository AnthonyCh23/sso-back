package org.core.otass.application.dto;

import java.math.BigDecimal;

public record GeoreferenciacionDTO(
    BigDecimal nLatitud,
    BigDecimal nLongitud,
    String gUbicacionReferencia,
    String cReferencia,
    String cDatosComplementariosDireccion,
    String tipoGeoreferencia
) {}