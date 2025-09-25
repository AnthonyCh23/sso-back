package org.core.otass.application.dto.movimientos;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class MovimientoAlmacenResponseDTO {
    private Integer id;
    private String tipoMovimiento; // nombre o código del maestro
    private String almacen;
    private String numeroMovimientoAlmacen;
    private LocalDateTime fecha;
    private Integer referenciaId;
    private Integer personaRecibeId;
    private String nombrePersonaRecibe;
    private List<MaterialMovimientoResponseDTO> materiales;
    private List<String> errores;
}
