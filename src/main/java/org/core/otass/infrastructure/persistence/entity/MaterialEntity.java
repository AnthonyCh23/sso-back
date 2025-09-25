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
@Table(name = "Material")
@Data
public class MaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMaterialId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cCodigo", nullable = false, length = 50)
    private String codigo;

    @Column(name = "cFamilia", nullable = false, length = 20)
    private String familia;

    @Column(name = "cGrupoBien", nullable = false, length = 20)
    private String grupoBien;

    @Column(name = "cSubGrupo", nullable = false, length = 20)
    private String subGrupo;

    @Column(name = "cSecuencia", nullable = false, length = 20)
    private String secuencia;

    @Column(name = "cNombre", nullable = false, length = 255)
    private String nombre;

    @Column(name = "cDescripcion", columnDefinition = "text")
    private String descripcion;

    @ManyToOne
    @JoinColumn(name = "nUnidadMedidaId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity unidadMedida;

    @Column(name = "cTipoMaterial", nullable = false, length = 20)
    private String tipoMaterial;

    @Column(name = "nPrecioPromedio")
    private BigDecimal precioPromedio = BigDecimal.ZERO;

    @Column(name = "nStockMinimo")
    private Integer stockMinimo = 0;

    @Column(name = "bEsActivo")
    private Boolean esActivo;

    @Column(name = "nCategoriaId")
    private Integer categoriaId;

    @Column(name = "cMarca", length = 255)
    private String marca;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @OneToMany(mappedBy = "material", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<StockEntity> stocks = new ArrayList<>();
}
