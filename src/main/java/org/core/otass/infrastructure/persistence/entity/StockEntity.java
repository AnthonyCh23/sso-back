package org.core.otass.infrastructure.persistence.entity;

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
@Table(name = "Stock")
@Data
public class StockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nStockId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nMaterialId", nullable = false)
    private MaterialEntity material;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nAlmacenId", nullable = false)
    private AlmacenEntity almacen;

    @Column(name = "nCantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "dFechaActualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;
}