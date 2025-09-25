package org.core.otass.application.dto.ubicacion;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UbicacionDTO {
    private BigDecimal latitud;
    private BigDecimal longitud;
    private BigDecimal velocidad;
}
