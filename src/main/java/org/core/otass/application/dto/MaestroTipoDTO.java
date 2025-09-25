package org.core.otass.application.dto;

public record MaestroTipoDTO(
    Integer id, 
    String nombre, 
    String codigo,
    String iconoNombre,
    Integer iconoId,
    String nomColor,
    String colorRgb
) {
    
}
