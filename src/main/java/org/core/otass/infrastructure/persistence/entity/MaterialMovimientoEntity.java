package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "MaterialMovimiento")
@Data
public class MaterialMovimientoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMaterialMovimientoId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nMovimientoAlmacenId")
    private MovimientoAlmacenEntity movimientoAlmacen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nMaterialId")
    private MaterialEntity material;

    @Column(name = "cCodigo", length = 50)
    private String codigo;

    @Column(name = "nCantidadSalida", precision = 10, scale = 2)
    private BigDecimal cantidadSalida;

    @Column(name = "nPrecioUnitario", precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "nValor", precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "nCantidadRequerida", precision = 10, scale = 2)
    private BigDecimal cantidadRequerida;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
