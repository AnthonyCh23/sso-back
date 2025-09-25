package org.core.otass.application.dto.inventario;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InventarioDTO {
    private Integer epsId;
    private Integer almacenId;
    private String tipoMaterial;
    private String nombreMaterial;
    private String codigoMaterial;
    private Integer stockActual;
    private Integer stockMinimo;
    private String unidadMedida;
    private BigDecimal precioPromedio;
    private String estadoStock;
}
