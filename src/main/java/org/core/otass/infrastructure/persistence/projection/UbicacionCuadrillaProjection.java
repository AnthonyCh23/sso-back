package org.core.otass.infrastructure.persistence.projection;

import java.math.BigDecimal;

public interface UbicacionCuadrillaProjection {
    Integer getCuadrillaId();
    BigDecimal getLatitud();
    BigDecimal getLongitud();
    String getIcono();
    String getColor();
    String getNombreCuadrilla();
    String getNumeroOrden();
    Integer getEstadoOrden();
    Integer getCantidadOrdenes();
    String getCodigoColorOrdenes();
}