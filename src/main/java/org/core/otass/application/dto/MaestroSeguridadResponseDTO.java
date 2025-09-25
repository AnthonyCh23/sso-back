package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO para listar respuesta de Maestro Seguridad")
public class MaestroSeguridadResponseDTO {
    private Integer maestroSeguridadId;
    private Integer sistemaId;
    private Integer item;
    private String codigo;
    private String nombre;
    private String valor;
    private String descripcion;
    private Boolean esEliminado;
}
