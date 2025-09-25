package org.core.otass.application.dto.valorizacion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RecursosHumanosDTO {
    private String nombreTrabajador;
    private String sufijo;
    private Double horasTrabajadas;
    private Double precioHoras;
    private Double total;
}

