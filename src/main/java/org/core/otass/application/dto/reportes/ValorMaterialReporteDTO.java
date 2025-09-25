package org.core.otass.application.dto.reportes;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValorMaterialReporteDTO {

    private Integer valorOrdenId;
    private String nroOrden;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private Integer cantidad;
    private Double totalOrden;
    private String descripcionRango;
    private String colorRango;
    private Double valorMedida;
    private String nombreMaterial;
    private Double totalDetalle;
}
