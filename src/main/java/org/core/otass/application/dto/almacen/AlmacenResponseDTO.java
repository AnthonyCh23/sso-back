package org.core.otass.application.dto.almacen;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlmacenResponseDTO {
    private Integer id;
    private Integer epsId;
    private String nombre;
    private String descripcion;
    private String ubicacion;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private Integer personalId;
    private String nombreEncargado;
    private String correoEncargado;
    private Boolean esEliminado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;
}
