package org.core.otass.application.dto.inventario;

public record MaterialStockDTO(
    Integer almacenId,
    String nombreAlmacen,
    String codigoMaterial,
    String nombreMaterial,
    String unidadMedida,
    Integer cantidadStock
) {}