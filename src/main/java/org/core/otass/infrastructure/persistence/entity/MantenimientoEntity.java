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

@Entity
@Table(name = "Mantenimiento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MantenimientoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMantenimientoId")
    private Integer id;

    @Column(name = "cNroOrdenMantenimiento", nullable = false, unique = true, length = 255)
    private String numeroOrden;

    @Column(name = "nAnio")
    private Integer anio;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @ManyToOne
    @JoinColumn(name = "nTipoMantenimientoId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoMantenimiento;

    @Column(name = "nAccesorioId")
    private Integer accesorioId;

    @Column(name = "cAccesorioCodigo", length = 255)
    private String accesorioCodigo;

    @Column(name = "cAccesorioNombre", length = 255)
    private String accesorioNombre;

    @ManyToOne
    @JoinColumn(name = "nTipoProgramacionId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoProgramacion;

    @Column(name = "cDireccion", length = 255)
    private String direccion;

    @Column(name = "cReferencia", length = 255)
    private String referencia;

    @Column(name = "nLatitud", precision = 10, scale = 8)
    private BigDecimal latitud;

    @Column(name = "nLongitud", precision = 11, scale = 8)
    private BigDecimal longitud;

    @Column(name = "cCircuito", length = 255)
    private String circuito;

    @Column(name = "cUbigeo", length = 255)
    private String ubigeo;

    @Column(name = "dFechaInicio")
    private LocalDateTime fechaInicio;

    @Column(name = "dFechaFin")
    private LocalDateTime fechaFin;

    @ManyToOne
    @JoinColumn(name = "nTipoServicioId", referencedColumnName = "nTipoServicioId")
    private TipoServicioEntity tipoServicio;

    @ManyToOne
    @JoinColumn(name = "nServicioId", referencedColumnName = "nServicioId")
    private ServicioEntity servicio;

    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @OneToMany(mappedBy = "mantenimiento", fetch = FetchType.LAZY)
    private List<ProgramacionEntity> programaciones;

    @ManyToOne
    @JoinColumn(name = "nColorId", referencedColumnName = "nColorId")
    private ColorEntity color;

    @Column(name = "nCantidadDias")
    private Integer cantidadDias;

    @Column(name = "nCantidadProgramacion")
    private Integer cantidadProgramacion;
}