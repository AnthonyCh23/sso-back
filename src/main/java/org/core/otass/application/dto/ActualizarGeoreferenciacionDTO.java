package org.core.otass.application.dto;

import java.math.BigDecimal;

public record ActualizarGeoreferenciacionDTO(
    BigDecimal nLatitud,
    BigDecimal nLongitud,
    String gUbicacionReferencia,
    String cReferencia,
    String cDatosComplementariosDireccion
) {}
