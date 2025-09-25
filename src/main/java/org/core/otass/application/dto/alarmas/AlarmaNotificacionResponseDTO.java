package org.core.otass.application.dto.alarmas;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlarmaNotificacionResponseDTO {
    private Integer alarmaNotificacionId;
    private Integer cuadrillaId;
    private String rgbColor;
    private String icono;
    private String cuadrilla;
    private String mensaje;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime hora;
    private String numeroOrden;
    private String tipoCuadrilla;
    private String nombreEncargado;
    private long alarmasActivas;
    private Boolean mantenerPantalla;
    private String estadoNombre;
}
