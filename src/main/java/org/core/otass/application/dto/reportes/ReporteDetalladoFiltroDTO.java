package org.core.otass.application.dto.reportes;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReporteDetalladoFiltroDTO {
    private Integer tipoTrabajoId;
    private Integer cuadrillaId;
    private Integer tipoCuadrillaId;
    private Integer zonaGeograficaId;
    private Integer estadoOrdenId;
    private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;
    private Integer epsId;
    private boolean esIncidente;
    private Integer turnoId;

    // Campos para mostrar los nombres legibles en el reporte
    private String tipoTrabajoNombre;
    private String cuadrillaNombre;
    private String tipoCuadrillaNombre;
    private String zonaGeograficaNombre;
    private String estadoNombre;
    private String epsNombre;

    private String codigoEstado;
    private Integer tipoServicioId;
    private List<ServicioIdDTO> servicios;
}
