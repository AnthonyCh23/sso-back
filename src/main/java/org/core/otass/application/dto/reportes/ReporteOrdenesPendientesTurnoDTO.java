package org.core.otass.application.dto.reportes;

import lombok.Data;
import java.time.LocalDateTime;
import org.core.otass.application.util.Constantes;

@Data
public class ReporteOrdenesPendientesTurnoDTO {
    private Integer id;
    private String numeroOrden;
    private String cuadrilla;
    private String supervisor;
    private String tipoServicio;
    private String servicio;
    private LocalDateTime fechaGeneracionOrden;
    private LocalDateTime fechaAsignacion;
    
    private Integer numeroReasignaciones; // Se setea luego en el service

    public String getfechaGeneracionOrdenStr() {
        return fechaGeneracionOrden == null ? "" : fechaGeneracionOrden.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }
    public String getfechaAsignacionStr() {
        return fechaAsignacion == null ? "" : fechaAsignacion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }
    // Constructor usado por el JPQL
    public ReporteOrdenesPendientesTurnoDTO(
        Integer id,
        String numeroOrden,
        String cuadrilla,
        String supervisor,
        String tipoServicio,
        String servicio,
        LocalDateTime fechaGeneracionOrden,
        LocalDateTime fechaAsignacion
    ) {
        this.id = id;
        this.numeroOrden = numeroOrden;
        this.cuadrilla = cuadrilla;
        this.supervisor = supervisor;
        this.tipoServicio = tipoServicio;
        this.servicio = servicio;
        this.fechaGeneracionOrden = fechaGeneracionOrden;
        this.fechaAsignacion = fechaAsignacion;
    }
}
