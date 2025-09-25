package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO para registrar eventos en la tabla HistorialEventoOrdentrabajo")
public class EventoMovilRequestDTO {
    private Integer epsId;
    private Integer ordenTrabajoId;
    private String  identificador;
    private String  codigo;
    private String  motivo;
    private Integer cuadrillaId;
    private BigDecimal latitud;
    private BigDecimal longitud;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    private LocalDateTime fechaMarcacion;
    private Integer usuarioRegistraId;
}
