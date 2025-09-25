package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

public record RutaGPSDTO(    
    Integer UbicacionGpsId,
    BigDecimal latitud,
    BigDecimal longitud,
    LocalTime hora 
) {}
