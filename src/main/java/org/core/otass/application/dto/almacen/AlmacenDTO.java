package org.core.otass.application.dto.almacen;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlmacenDTO {
    private Integer id;
    private String nombre;
    private String descripcion;
    private String ubicacion;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private Integer personalId;
    private String nombreEncargado;
    private String correoEncargado;
    
}
