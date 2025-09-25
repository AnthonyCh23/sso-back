package org.core.otass.application.dto.materiales;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class MovimientoAlmacenRequestDTO {
    private Integer epsId;
    private String codigoTipoMovimiento;
    private LocalDateTime fecha;
    private Integer almacenId;
    private Integer referenciaId;
    private Integer personaRecibeId;
    private List<MaterialMovimientoRequestDTO> materiales;
}
