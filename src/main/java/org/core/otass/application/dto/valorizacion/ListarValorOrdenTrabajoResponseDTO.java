package org.core.otass.application.dto.valorizacion;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListarValorOrdenTrabajoResponseDTO {
    private Integer ordenTrabajoId;
    private Integer valoracionId;
    private String numeroOrden;
    private String tipoOrden;
    private String direccion;
    private String areaEncargado;
    private Double recursosHumanos;
    private Double maquinaria;
    private Double material;
    private Double total;
    private LocalDateTime fechaCreacion;
}
