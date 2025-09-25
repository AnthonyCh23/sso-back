package org.core.otass.application.dto.mantenimiento;

import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProgramacionResponseDTO {
    private Integer id;
    private String direccion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private String numeroOrdenTrabajo;
    private Integer placaId;
    private Integer cuadrillaId;
}
