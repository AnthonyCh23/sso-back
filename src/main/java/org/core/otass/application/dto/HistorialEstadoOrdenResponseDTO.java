package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialEstadoOrdenResponseDTO {

    private Integer id;
    private Integer estadoOrdenAnteriorId;
    private Integer estadoOrdenNuevoId;
    private String motivo;
    private Integer cuadrillaId;
    private LocalDateTime fechaCreacion;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private Integer linea;
    private String nombreCuadrilla;
    private String nombreEstadoOrdenNuevo;
    private String colorEstadoOrdenNuevo;
    private LocalDateTime fechaInicio;
}
