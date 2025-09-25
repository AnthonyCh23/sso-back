package org.core.otass.application.dto.almacen;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlmacenRequestDTO {
    private Integer almacenId;
    private Integer epsId;
    private String nombre;
    private String descripcion;
    private String ubicacion;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private Integer personalId;
}
