package org.core.otass.application.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO para listar ordenes de trabajo")
public class ListarOrdenRequestDTO {
    
    @NotNull(message = "El ID del eps es obligatorio")
    @Schema(example = "1")
    private Integer epsId;

    @Schema(example = "true")
    private Boolean esIncidente;

    @Size(max = 255, message = "El número de orden no puede exceder 255 caracteres")
    @Pattern(regexp = "\\d+", message = "El número de orden debe contener solo dígitos")
    @Schema(example = "20250000002")
    private String numeroOrden;

    @Schema(example = "1")
    private Integer tipoOrden;

    @Schema(example = "1")
    private Integer estadoOrden;

    @Schema(example = "1")
    private Integer supervisor;

    @Schema(example = "0000001")
    private String numeroConexion;

    @Schema(description = "Fecha de creación de la orden de trabajo (formato ISO 8601).", example = "2025-05-01T08:00:00")
    private LocalDateTime fechaDesde;

    @Schema(description = "Fecha de finalización de la orden de trabajo (formato ISO 8601).", example = "2025-05-20T18:00:00")
    private LocalDateTime fechaHasta;

    @Schema(description = "Número de página para el paginado.", example = "1")
    private Integer  pagina;

    @Schema(description = "Tamaño de items por página.", example = "10")
    private Integer  tamanioPagina;
}
