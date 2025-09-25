package org.core.otass.application.util;

import java.time.Duration;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConversionHora {
    private final long dias;
    private final long horas;
    private final long minutos;

    public ConversionHora(int totalMinutos) {
        Duration duration = Duration.ofMinutes(totalMinutos);
        this.dias = duration.toDays();
        this.horas = duration.toHours() % 24;
        this.minutos = duration.toMinutes() % 60;
    }

    @JsonValue
    public String formatoTiempo() {

        StringBuilder sb = new StringBuilder();

        if (dias > 0) sb.append(dias).append(" D, ");
        if (dias > 0 || horas > 0) sb.append(horas).append(" H y ");
        sb.append(minutos).append(" M");

        return sb.toString();
    }

}
