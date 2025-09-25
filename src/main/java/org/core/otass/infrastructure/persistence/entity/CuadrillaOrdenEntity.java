package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "Cuadrilla")
public class CuadrillaOrdenEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nCuadrillaId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId")
    private EpsEntity eps;

    @ManyToOne
    @JoinColumn(name = "nTipoCuadrillaId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoCuadrilla;

    @ManyToOne
    @JoinColumn(name = "nTipoOrdenId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoOrden;

    @ManyToOne
    @JoinColumn(name = "nTurnoId", referencedColumnName = "nTurnoId")
    private TurnoEntity turno;

    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @Column(name = "cNombre")
    private String nombreCuadrilla;

    @Column(name = "cPlacaVehiculo")
    private String placaVehiculo;

    @ManyToOne
    @JoinColumn(name = "nTipoMovilidadId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoMovilidad;

    @ManyToOne
    @JoinColumn(name = "nPlacaId", referencedColumnName = "nPlacaId")
    private PlacaEntity placa;

    @Column(name = "nCantidadCombustible")
    private BigDecimal cantidadCombustible;

    @ManyToOne
    @JoinColumn(name = "nIconoId", referencedColumnName = "nIconoId")
    private IconoEntity icono;

    @ManyToOne
    @JoinColumn(name = "nColorId", referencedColumnName = "nColorId")
    private ColorEntity color;

    @ManyToOne
    @JoinColumn(name = "nTecnicoEncargadoId", referencedColumnName = "nPersonalId")
    private PersonalEntity encargado;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
