package org.core.otass.application.dto.eventos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CuadrillaEventoResponseDTO {
    private Integer historialEventoId;
    private String nombreCuadrilla;
    private LocalDateTime fechaCreacion;
    private LocalDate fecha;
    private String hora;
    private String nombreEvento;
    private String motivo;
    private List<ArchivoAdjuntoResponseDTO> adjuntos;

    public CuadrillaEventoResponseDTO(
        Integer historialEventoId,
        String nombreCuadrilla,
        LocalDateTime fechaCreacion,
        String nombreEvento,
        String motivo
    ) {
        this.historialEventoId = historialEventoId;
        this.nombreCuadrilla = nombreCuadrilla;
        this.fechaCreacion = fechaCreacion;
        this.fecha = fechaCreacion.toLocalDate();
        this.hora = fechaCreacion.toLocalTime().toString().substring(0, 5);
        this.nombreEvento = nombreEvento;
        this.motivo = motivo;
    }
}