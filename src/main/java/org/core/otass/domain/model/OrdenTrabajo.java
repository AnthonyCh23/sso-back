package org.core.otass.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrdenTrabajo {

    private Integer id;
    private Integer epsId;
    private String numero;
    private Integer tipoOrdenId;
    private Integer estadoId;
    private Integer prioridad;
    private boolean esIncidente;
    private String cliente;
    private String circuito;
    private String grupoFacturacion;
    private String situacionConexion;
    private String condicionConexion;
    private BigDecimal saldoActual;
    private String direccion;
    private Integer supervisorId;
    private String numeroConexion;
    private String referencia;
    private String usuarioReporta;
    private String numeroDocumento;
    private String telefonoResidencial;
    private String telefonoCelular;
    private Integer departamento;
    private Integer provincia;
    private Integer distrito;
    private Integer circuitoId;
    private String datosComplementariosDireccion;
    private Integer tipoServicioId;
    private Integer servicioId;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String descripcion;
    private Boolean esEliminado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private LocalDateTime fechaCreacion; 
}
