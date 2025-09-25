package org.core.otass.application.dto.reportes;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoActualOrdenDTO {
    private String nroOrden;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private Integer estadoCalorId;
    private String estadoCalor;
    private Integer iconoId;
    private String iconoNombre;
    private String estadoActual;
    private String fechaEstado; // Formato "dd/MM/yyyy'T'HH:mm"
    private Long tiempoMinutos;
    private String color;
}
