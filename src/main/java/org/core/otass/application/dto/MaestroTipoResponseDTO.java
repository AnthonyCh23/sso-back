package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record MaestroTipoResponseDTO (
    Integer id, 
    Integer epsId,
    String nombre, 
    String codigo,
    String descripcion,   
    String identificador,
    Boolean esEliminado,   
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion,
    String iconoNombre,
    Integer iconoId,
    Integer colorId,
    String nomColor,
    String colorRgb
) {
    
}
