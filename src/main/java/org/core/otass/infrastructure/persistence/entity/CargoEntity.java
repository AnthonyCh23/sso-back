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

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Cargo")
public class CargoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nCargoId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cNombre", length = 150)
    private String cNombre;

    @Column(name = "cCodigo", length = 4)
    private String codigo;

    @Column(name = "cDescripcion", length = 255)
    private String cDescripcion;

    @Column(name = "bEsEliminado")
    private Boolean bEsEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime dFechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime dFechaModificacion;

    @Column(name = "nCostoHH")
    private Double nCostoHH;

    public CargoEntity(Integer id) {
        this.id = id;
    }
}
