package org.core.otass.application.dto.catastro;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO para la lista de catastros")
public class ListaCatastroRequestDTO {
    @NotNull(message = "El ID de la EPS es obligatorio")
    @Schema(example = "1")
    private Integer epsId;

    @Size(max = 255, message = "El número de catastro no puede exceder 255 caracteres")
    @Schema(example = "20250000001")
    private String nroCatastro;

    private String codigoCatastro;

    @Size(max = 255, message = "El número de orden no puede exceder 255 caracteres")
    @Schema(example = "20250000002")
    private String numeroOrden;

    @Schema(example = "1")
    private Integer activoCatastroId;

    @Schema(description = "Fecha de creación de catastro (formato ISO 8601).", example = "2025-05-01T08:00:00")
    private LocalDateTime fechaDesde;

    @Schema(description = "Fecha de finalización de catastro (formato ISO 8601).", example = "2025-05-20T18:00:00")
    private LocalDateTime fechaHasta;

    @Schema(example = "1")
    private Integer estadoCatastroId;

    @Schema(description = "Número de página para el paginado.", example = "1")
    private Integer pagina;

    @Schema(description = "Tamaño de items por página.", example = "10")
    private Integer tamanioPagina;
}