package org.core.otass.application.dto.reportes;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.core.otass.application.util.Constantes;

@Data
public class EficienciaCuadrillaSedaparDTO {
    private String numeroOrden;
    private String tipoServicio;
    private String servicio;
    private String numeroConexion;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaAsignada;
    private LocalDateTime fechaLlegadaCampo;
    private String estado;
    private Long minutosDemora;

    public EficienciaCuadrillaSedaparDTO(
        String numeroOrden,
        String tipoServicio,
        String servicio,
        String numeroConexion,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaAsignada,
        LocalDateTime fechaLlegadaCampo,
        String estado,
        Long minutosDemora
    ) {
        this.numeroOrden = numeroOrden;
        this.tipoServicio = tipoServicio;
        this.servicio = servicio;
        this.numeroConexion = numeroConexion;
        this.fechaRegistro = fechaRegistro;
        this.fechaAsignada = fechaAsignada;
        this.fechaLlegadaCampo = fechaLlegadaCampo;
        this.estado = estado;
        this.minutosDemora = minutosDemora;
    }
     private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE);

    public String getFechaRegistroFormateada() {
        return fechaRegistro != null ? fechaRegistro.format(FORMATTER) : "";
    }

    public String getFechaAsignadaFormateada() {
        return fechaAsignada != null ? fechaAsignada.format(FORMATTER) : "";
    }

    public String getFechaLlegadaCampoFormateada() {
        return fechaLlegadaCampo != null ? fechaLlegadaCampo.format(FORMATTER) : "";
    }

    public String getMinutosDemoraFormateado() {
        if (minutosDemora == null) return "";
    long horas = minutosDemora / 3600;
    long minutos = (minutosDemora % 3600) / 60;
    long segundos = minutosDemora % 60;
    StringBuilder sb = new StringBuilder();
    if (horas > 0) sb.append(horas).append("h ");
    if (minutos > 0 || horas > 0) sb.append(minutos).append("min ");
    sb.append(segundos).append("s");
    return sb.toString().trim();
    }
}