package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data

public class ReporteCalorRequestDTO {
private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;
    private Integer epsId;
    private Integer tipoServicioId;
    private String nroOrden;
    private List<EstadoCalorId> estadoCalorIds;
}
