package org.core.otass.application.dto.alarmas;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlarmasEnCuadrillaResponseDTO {
    private Integer alarmaCuadrillaId;
    private String alarma;
    private String estado;
    private String accionesCorrectivas;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime fechaActivacion;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime fechaAccionCorrectiva;
    private Boolean mantenerPantalla;
}
