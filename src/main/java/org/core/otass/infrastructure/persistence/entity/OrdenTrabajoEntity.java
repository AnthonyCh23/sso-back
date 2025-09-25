package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Entity
@Table(name = "OrdenTrabajo")
public class OrdenTrabajoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nOrdenTrabajoId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cNroOrden", length = 255, nullable = false, unique = true)
    private String numeroOrden;

    @ManyToOne
    @JoinColumn(name = "nTipoOrdenId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoOrden;

    @ManyToOne
    @JoinColumn(name = "nEstadoOrdenTrabajoId", referencedColumnName = "nMaestroEstadoId")
    private MaestroEstadoEntity estadoOrdenTrabajo;

    @ManyToOne
    @JoinColumn(name = "nPrioridad", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity prioridad;

    @Column(name = "bEsIncidente")
    private Boolean esIncidente;

    @ManyToOne
    @JoinColumn(name = "nSupervisorId", referencedColumnName = "nPersonalId")
    private PersonalEntity supervisor;

    @Column(name = "cNroConexion", length = 255)
    private String numeroConexion;

    @Column(name = "cCliente", length = 255)
    private String cliente;

    @Column(name = "cCircuito", length = 255)
    private String circuitoCliente;

    @Column(name = "cGrupoFacturacion", length = 255)
    private String grupoFacturacion;

    @Column(name = "cSituacionConexion", length = 255)
    private String situacionConexion;

    @Column(name = "cCondicionConexion", length = 255)
    private String condicionConexion;

    @Column(name = "nSaldoActual", precision = 15, scale = 2)
    private BigDecimal saldoActual;

    @Column(name = "cDireccion", length = 255)
    private String direccion;

    @Column(name = "cReferencia", length = 255)
    private String referencia;

    @Column(name = "cUsuarioReporta", length = 255)
    private String usuarioReporta;

    @Column(name = "cNroDocumento", length = 12)
    private String numeroDocumento;

    @Column(name = "cTelefonoResidencial", length = 12)
    private String telefonoResidencial;

    @Column(name = "cTelefonoCelular", length = 12)
    private String telefonoCelular;

    @Column(name = "gUbicacionReferencia")
    // @Lob // Indica que la columna es un Large Object (BLOB)
    private String ubicacionReferencia;  // Podrías usar un tipo de datos adecuado si tienes soporte de geometry

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nDepartamentoId", referencedColumnName = "nUbigeoId")
    private UbigeoEntity departamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nProvinciaId", referencedColumnName = "nUbigeoId")
    private UbigeoEntity provincia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nDistritoId", referencedColumnName = "nUbigeoId")
    private UbigeoEntity distrito;

    @ManyToOne
    @JoinColumn(name = "nCircuitoId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity circuito;
 
    @Column(name = "cDatosComplementariosDireccion", length = 255)
    private String datosComplementariosDireccion;

    @ManyToOne
    @JoinColumn(name = "nTipoServicioId", referencedColumnName = "nTipoServicioId")
    private TipoServicioEntity tipoServicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nServicioId", referencedColumnName = "nServicioId")
    private ServicioEntity servicio;

    @ManyToOne
    @JoinColumn(name = "nMotivoCancelacionId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity motivoCancelacion;

    @Column(name = "cMotivoCancelacion")
    private String motivoCancelacionTexto;

    @Column(name = "nLatitud", precision = 10, scale = 8)
    private BigDecimal latitud;

    @Column(name = "nLongitud", precision = 11, scale = 8)
    private BigDecimal longitud;

    @Column(name = "cDescripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "dFechaInicio")
    private LocalDateTime fechaInicio;

    @Column(name = "dFechaFinalizacion")
    private LocalDateTime fechaFinalizacion;

    @ManyToOne
    @JoinColumn(name = "nUsuarioCreacionId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioCreacion;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "bEsCorreoNotificacion")
    private Boolean esCorreoNotificacion;

    @Column(name = "cCorreoNotificacion", length = 100)
    private String correoNotificacion;

    @Column(name = "cNumeroMedidor", length = 12)
    private String numeroMedidor;

    @ManyToOne
    @JoinColumn(name = "nModalidadAtencionId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity modalidadAtencion;

    @OneToMany(mappedBy = "ordenTrabajo", fetch = FetchType.LAZY)
    private List<OrdenTrabajoCuadrillaEntity> ordenTrabajoCuadrilla;
      
    @Column(name = "bTieneFirma")
    private Boolean tieneFirma;

    @Column(name = "cComentarioCierre", length = 250)
    private String comentarioCierre;

    @ManyToOne
    @JoinColumn(name = "nEstadoCalorId", referencedColumnName = "nMaestroTipoId", nullable = true)
    private MaestroTipoEntity estadoCalor;

    // Relación hacia la orden principal
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nOrdenTrabajoPrincipalId", referencedColumnName = "nOrdenTrabajoId")
    private OrdenTrabajoEntity ordenPrincipal;

    // Relación hacia las órdenes hijas
    @OneToMany(mappedBy = "ordenPrincipal", fetch = FetchType.LAZY)
    private List<OrdenTrabajoEntity> ordenesRelacionadas;

}
