package org.core.otass.application.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record RutaCuadrillaResponseDTO(
    Integer DispositivoId,
    Integer CuadrillaId,
    LocalDate fechaCreacion, // Solo la fecha
    LocalTime horaInicio, // Primera hora del día
    LocalTime horaFin, // Última hora del día
    List<RutaGPSDTO> rutas // Lista de ubicaciones
) {}
