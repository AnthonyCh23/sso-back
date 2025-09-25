package org.core.otass.application.dto;

import java.time.LocalDateTime;

public record TipoServicioListadoDTO( 
    Integer id,
    String tipoServicio,
    String codigo,
    String descripcion,
    LocalDateTime fechaCreacion,
    String tipoCuadrilla,
    String formato,
    String formulario) {
}
