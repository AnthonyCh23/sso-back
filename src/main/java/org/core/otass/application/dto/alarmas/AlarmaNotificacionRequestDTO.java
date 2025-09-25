package org.core.otass.application.dto.alarmas;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
public class AlarmaNotificacionRequestDTO {
    @NotNull(message = "El epsId es obligatorio")
    @Positive(message = "El epsId debe ser un número positivo")
    private Integer epsId;

    @NotEmpty(message = "La lista de notificaciones no puede estar vacía")
    private List<@Valid AlarmaNotificacionList> listaNotificaciones;

    @Data
    public static class AlarmaNotificacionList {
        @NotNull(message = "El cuadrillaId es obligatorio")
        @Positive(message = "El cuadrillaId debe ser un número positivo")
        private Integer cuadrillaId;

        private Integer ordenTrabajoId;

        @NotNull(message = "El código de alarma es obligatorio")
        @Pattern(regexp = "[A-Za-z0-9]{1,10}", message = "El código debe ser alfanumérico y máximo 10 caracteres")
        private String codigo;

        @NotNull(message = "La hora es obligatoria")
        @Pattern(regexp = "^([0-1]?[0-9]|2[0-3]):[0-5][0-9]:[0-5][0-9]$", 
                message = "La hora debe tener formato HH:mm:ss")
        private String hora;
    }
}
