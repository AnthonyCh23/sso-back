package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.eventos.CuadrillaEventoResponseDTO;
import org.core.otass.application.dto.ordenes.OrdenTrabajoReferenciaDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class OrdenTrabajoDTO{
    private Integer nOrdenTrabajoId;
    private String cNroOrden;
    private Integer nTipoOrdenId;
    private String tipoOrdenDescripcion;
    private Integer nEstadoOrdenTrabajoId;
    private String estadoOrdenTrabajoDescripcion;
    private Integer nPrioridad;
    private Boolean bEsIncidente;
    private String cCliente;
    private String cCircuito;
    private String grupoFacturacion;
    private String situacionConexion;
    private String condicionConexion;
    private BigDecimal nSaldoActual;
    private String cDireccion;
    private Integer supervisorId;
    private String numeroConexion;
    private String supervisorDescripcion;
    private String cReferencia;
    private String usuarioReporta;
    private String numeroDocumento;
    private String telefonoResidencial;
    private String telefonoCelular;
    private Integer departamentoId;
    private String departamento;
    private Integer provinciaId;
    private String provincia;
    private Integer distritoId;
    private String distrito;
    private Integer circuitoId;
    private String datosComplementariosDireccion;
    private Integer tipoServicioId;
    private Integer servicioId;
    private BigDecimal nLatitud;
    private BigDecimal nLongitud;
    private String descripcion;
    private LocalDateTime dFechaInicio;
    private LocalDateTime dFechaFinalizacion;
    private LocalDateTime fechaCreacion;
    private String estadoOrdenTrabajoColor;
    private Boolean esCorreoNotificacion;
    private String correoNotificacion;
    private String gUbicacionReferencia;
    private String nombrePrioridad;
    private String numeroMedidor;
    private Integer modalidadAtencionId;
    private String formatoId;
    private String formatoNombre;
    private List<HistorialEstadoOrdenResponseDTO> listaHistorial;
    private List<FormularioOrdenTrabajoDTO> listaFormularios;
    private List<CuadrillaEventoResponseDTO> eventos;
    //Referencias a otras órdenes de trabajo
    private Integer idOrdenPrincipal;              // Si esta orden es hija
    private String numeroOrdenPrincipal;           // Numero de la orden padre
    private List<OrdenTrabajoReferenciaDTO> hijas; // Hijas si es padre
    
    public OrdenTrabajoDTO(Integer nOrdenTrabajoId, String cNroOrden, Integer nTipoOrdenId, String tipoOrdenDescripcion,
            Integer nEstadoOrdenTrabajoId, String estadoOrdenTrabajoDescripcion, Integer nPrioridad,
            Boolean bEsIncidente, String cCliente, String cCircuito, String grupoFacturacion, String situacionConexion,
            String condicionConexion, BigDecimal nSaldoActual, String cDireccion, Integer supervisorId,
            String numeroConexion, String supervisorDescripcion, String cReferencia, String usuarioReporta,
            String numeroDocumento, String telefonoResidencial, String telefonoCelular, Integer departamentoId,
            String departamento, Integer provinciaId, String provincia, Integer distritoId, String distrito, 
            Integer circuitoId, String datosComplementariosDireccion, Integer tipoServicioId, Integer servicioId, 
            BigDecimal nLatitud, BigDecimal nLongitud, String descripcion, LocalDateTime dFechaInicio, 
            LocalDateTime dFechaFinalizacion, LocalDateTime fechaCreacion, String estadoOrdenTrabajoColor, Boolean esCorreoNotificacion,
            String correoNotificacion,String nombrePrioridad, String numeroMedidor, Integer modalidadAtencionId, String formatoId,
            String formatoNombre) {
        this.nOrdenTrabajoId = nOrdenTrabajoId;
        this.cNroOrden = cNroOrden;
        this.nTipoOrdenId = nTipoOrdenId;
        this.tipoOrdenDescripcion = tipoOrdenDescripcion;
        this.nEstadoOrdenTrabajoId = nEstadoOrdenTrabajoId;
        this.estadoOrdenTrabajoDescripcion = estadoOrdenTrabajoDescripcion;
        this.nPrioridad = nPrioridad;
        this.bEsIncidente = bEsIncidente;
        this.cCliente = cCliente;
        this.cCircuito = cCircuito;
        this.grupoFacturacion = grupoFacturacion;
        this.situacionConexion = situacionConexion;
        this.condicionConexion = condicionConexion;
        this.nSaldoActual = nSaldoActual;
        this.cDireccion = cDireccion;
        this.supervisorId = supervisorId;
        this.numeroConexion = numeroConexion;
        this.supervisorDescripcion = supervisorDescripcion;
        this.cReferencia = cReferencia;
        this.usuarioReporta = usuarioReporta;
        this.numeroDocumento = numeroDocumento;
        this.telefonoResidencial = telefonoResidencial;
        this.telefonoCelular = telefonoCelular;
        this.departamentoId = departamentoId;
        this.departamento = departamento;
        this.provinciaId = provinciaId;
        this.provincia = provincia;
        this.distritoId = distritoId;
        this.distrito = distrito;
        this.circuitoId = circuitoId;
        this.datosComplementariosDireccion = datosComplementariosDireccion;
        this.tipoServicioId = tipoServicioId;
        this.servicioId = servicioId;
        this.nLatitud = nLatitud;
        this.nLongitud = nLongitud;
        this.descripcion = descripcion;
        this.dFechaInicio = dFechaInicio;
        this.dFechaFinalizacion = dFechaFinalizacion;
        this.fechaCreacion = fechaCreacion;
        this.estadoOrdenTrabajoColor = estadoOrdenTrabajoColor;
        this.esCorreoNotificacion = esCorreoNotificacion;
        this.correoNotificacion = correoNotificacion;
        this.nombrePrioridad = nombrePrioridad;
        this.numeroMedidor = numeroMedidor;
        this.modalidadAtencionId = modalidadAtencionId;
        this.formatoId = formatoId;
        this.formatoNombre = formatoNombre;
    }
}

