package org.core.otass.application.dto.valorizacion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DetalleDTO {
    private Integer id;
    private String tipo;
    private String codigo;
    private String nombre;
    private String unidad;
    private Double valorMedida;
    private Double costo;
    private Double total;
}
