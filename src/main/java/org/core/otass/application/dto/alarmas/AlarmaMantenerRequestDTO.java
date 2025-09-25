package org.core.otass.application.dto.alarmas;

import lombok.Data;

@Data
public class AlarmaMantenerRequestDTO {
    private Integer epsId;
    private Integer alarmaNotificacionId;
    private Boolean mantenerPantalla;
}
