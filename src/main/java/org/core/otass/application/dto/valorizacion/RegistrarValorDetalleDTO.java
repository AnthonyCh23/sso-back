package org.core.otass.application.dto.valorizacion;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegistrarValorDetalleDTO {

    @NotNull(message = "ordenTrabajoId no debe ser nulo")
    private Integer ordenTrabajoId;
    
    @NotNull(message = "tipoValorId no debe ser nulo")
    private Integer tipoValorId;
    
    @NotNull(message = "materialId no debe ser nulo")
    private Integer materialId;

    @NotNull(message = "valorMedida no debe ser nulo")
    private Double valorMedida;

    @NotNull(message = "costo no debe ser nulo")
    private Double costo;

    @NotNull(message = "total no debe ser nulo")
    private Double total;
}
