package org.core.otass.application.dto.mantenimiento;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdenTrabajoGeneradaDTO {
    private String numeroOrden;
    private String numeroOrdenTrabajo;
}
