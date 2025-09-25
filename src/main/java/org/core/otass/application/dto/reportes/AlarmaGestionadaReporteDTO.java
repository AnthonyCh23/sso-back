package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.core.otass.application.util.Constantes;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlarmaGestionadaReporteDTO {
    private Integer id;
    private String numeroOrden;
    private String nombreAlarma;
    private String nombreCuadrilla;
    private String supervisor;
    private LocalDateTime fechaAlarma;
    private String estadoAlarma;
    private LocalDateTime fechaReconocida;
    private String reconocidaPor;
    private LocalDateTime fechaGestionada;
    private String gestionadaPor;
    private String comentarios;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE);

    public String getFechaAlarmaStr() {
        return fechaAlarma != null ? fechaAlarma.format(FORMATTER) : "";
    }

    public String getFechaReconocidaStr() {
        return fechaReconocida != null ? fechaReconocida.format(FORMATTER) : "";
    }

    public String getFechaGestionadaStr() {
        return fechaGestionada != null ? fechaGestionada.format(FORMATTER) : "";
    }

    public String getComentariosStr() {
        return comentarios != null ? comentarios : "";
    }
}
