package org.core.otass.infrastructure.persistence.entity;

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
import lombok.Data;

@Entity
@Table(name = "MovimientoAlmacen")
@Data
public class MovimientoAlmacenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMovimientoAlmacenId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cNroMovimientoAlmacen", length = 255, nullable = false, unique = true)
    private String numeroMovimientoAlmacen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nTipoMovimientoId")
    private MaestroTipoEntity tipoMovimiento;

    @Column(name = "dFecha")
    private LocalDateTime fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nAlmacenId")
    private AlmacenEntity almacen;

    @Column(name = "nReferenciaId")
    private Integer referenciaId;

    @Column(name = "nPersonaRecibeId")
    private Integer personaRecibeId;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    // Relación con MaterialMovimiento
    @OneToMany(mappedBy = "movimientoAlmacen", fetch = FetchType.LAZY)
    private List<MaterialMovimientoEntity> materiales;
}
