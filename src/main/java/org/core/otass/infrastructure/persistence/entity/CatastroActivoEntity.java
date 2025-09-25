package org.core.otass.infrastructure.persistence.entity;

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

@Entity
@Table(name = "CatastroActivos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CatastroActivoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nCatastroActivosId")
    private Integer id;

    @Column(name = "cCodigo")
    private String codigo;

    @ManyToOne
    @JoinColumn(name = "nTipoActivoId")
    private MaestroTipoActivoEntity tipoActivo;

    @Column(name = "cDescripcion")
    private String descripcion;

    @Column(name = "nLatitud")
    private Double latitud;

    @Column(name = "nLongitud")
    private Double longitud;

    @Column(name = "cDireccion")
    private String direccion;

    @Column(name = "cReferencia")
    private String referencia;

    @Column(name = "cSectorOperacional")
    private String sectorOperacional;

    @Column(name = "cActivoOrigen")
    private String activoOrigen;

    @Column(name = "dfechaIntervencion")
    private LocalDateTime fechaIntervencion;

    @Column(name = "cCodigoCatastro")
    private String codigoCatastro;

    @Column(name = "cDiametro1")
    private String diametro1;

    @Column(name = "cDiametro2")
    private String diametro2;

    @Column(name = "cProfundidad")
    private String profundidad;

    @ManyToOne
    @JoinColumn(name = "nMaterialId")
    private MaestroTipoActivoEntity material;

    @Column(name = "cClase")
    private String clase;

    @ManyToOne
    @JoinColumn(name = "nEstadoId")
    private MaestroTipoActivoEntity estado;

    @Column(name = "nN_emboquillados")
    private String nEmboquillados;

    @Column(name = "nVueltas_totales")
    private String vueltasTotales;

    @Column(name = "nVueltas_abierta")
    private String vueltasAbierta;

    @ManyToOne
    @JoinColumn(name = "nEmplazamientoId")
    private MaestroTipoActivoEntity emplazamiento;

    @ManyToOne
    @JoinColumn(name = "nOperatividadId")
    private MaestroTipoActivoEntity operatividad;

    @Column(name = "cPresion_up")
    private String presionUp;

    @Column(name = "cPresion_down")
    private String presionDown;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado = false;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @ManyToOne
    @JoinColumn(name = "nOrdenTrabajoId")
    private OrdenTrabajoEntity ordenTrabajo;

    @ManyToOne
    @JoinColumn(name = "nMaestroEstadoId")
    private MaestroEstadoEntity maestroEstado;

    @Column(name = "cNroCatastro")
    private String nroCatastro;

    @ManyToOne
    @JoinColumn(name = "nUnidadMedidaDiametro1Id")
    private MaestroTipoActivoEntity unidadMedidaDiametro1;

    @ManyToOne
    @JoinColumn(name = "nUnidadMedidaDiametro2Id")
    private MaestroTipoActivoEntity unidadMedidaDiametro2;

    @ManyToOne
    @JoinColumn(name = "nDiametro1Id")
    private MaestroTipoActivoEntity diametroId1;

    @ManyToOne
    @JoinColumn(name = "nDiametro2Id")
    private MaestroTipoActivoEntity diametroId2;

    @ManyToOne
    @JoinColumn(name = "nClaseId")
    private MaestroTipoActivoEntity claseId;

    @ManyToOne
    @JoinColumn(name = "nUsuarioRegistraId")
    private UsuarioEntity usuarioRegistra;

    @ManyToOne
    @JoinColumn(name = "nUsuarioModificaId")
    private UsuarioEntity usuarioModifica;

    @Column(name = "nLongitudActivo")
    private Double longitudActivo;

    @ManyToOne
    @JoinColumn(name = "nTipoCatastro")
    private MaestroTipoActivoEntity tipoCatastroId;

    @ManyToOne
    @JoinColumn(name = "nPavimentoId")
    private MaestroTipoActivoEntity pavimentoId;
}
