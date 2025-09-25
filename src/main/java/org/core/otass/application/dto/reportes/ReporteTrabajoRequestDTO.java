package org.core.otass.application.dto.reportes;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data

public class ReporteTrabajoRequestDTO {
    private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;
    private Integer epsId;
    private Integer tipoServicioId;
    private String nroOrden;
    private List<ServicioIdDTO> servicios;
}
