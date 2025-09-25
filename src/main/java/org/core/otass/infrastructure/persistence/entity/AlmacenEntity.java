package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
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
@Table(name = "Almacen")
@Data
public class AlmacenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAlmacenId", nullable = false, updatable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cNombre", nullable = false, length = 255)
    private String nombre;

    @Column(name = "cDescripcion", columnDefinition = "text")
    private String descripcion;

    @Column(name = "cUbicacion", length = 255)
    private String ubicacion;

    @Column(name = "nLatitud", precision = 10, scale = 8)
    private BigDecimal latitud;

    @Column(name = "nLongitud", precision = 11, scale = 8)
    private BigDecimal longitud;

    @ManyToOne
    @JoinColumn(name = "nEncargadoId", referencedColumnName = "nPersonalId")
    private PersonalEntity encargado;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @OneToMany(mappedBy = "almacen", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<StockEntity> stocks = new ArrayList<>();
    
}
