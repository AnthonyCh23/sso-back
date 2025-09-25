package org.core.otass.application.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import org.core.otass.application.util.Constantes;

@Data
@AllArgsConstructor
public class ReporteDetalladoDTO {
    private Integer id;
    private String numeroOrden;
    private String tipoOrdenDescripcion;
    private String cuadrillaDescripcion;
    private String tipoCuadrillaDescripcion;
    private String zonaGeografica; // dis.nombre
    private String estadoOrdenTrabajoDescripcion;
    private String circuitoCliente;
    private String tipoServicioDescripcion;
    private String servicio;
    private String supervisorDescripcion;
    private String encargadoDescripcion;
    private String datosComplementariosDireccion;
    private String motivoCancelacionTexto;
    private String comentarioCierre;
    private String numeroConexion;
    private String prioridad;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaFinalizacion;
    private String usuarioModificaNombre;
    private String motivoCancelacion;
    private String cliente;
    private LocalDateTime fechaAsignacion;

    public String getFechaCreacionFormateada() {
        return fechaCreacion != null ? fechaCreacion.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }
    public String getFechaFinalizacionFormateada() {
        return fechaFinalizacion != null ? fechaFinalizacion.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }
    public String getFechaAsignacionFormateada() {
    return fechaAsignacion != null
        ? fechaAsignacion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE))
        : "-";
}
}
