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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Placa")
public class PlacaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nPlacaId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cCodigo", nullable = false, length = 25)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nTipoVehiculoId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoVehiculo;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    public PlacaEntity(Integer id) {
        this.id = id;
    }
}
