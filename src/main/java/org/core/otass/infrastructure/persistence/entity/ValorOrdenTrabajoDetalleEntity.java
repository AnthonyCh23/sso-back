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
@Table(name = "ValorOrdenTrabajoDetalle")
public class ValorOrdenTrabajoDetalleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nValorOrdenDetalleId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nValorOrdenId", referencedColumnName = "nValorOrdenId")
    private ValorOrdenTrabajoEntity valorOrden;

    @ManyToOne
    @JoinColumn(name = "nTipoValor", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipoValor;

    @ManyToOne
    @JoinColumn(name = "nPersonalId", referencedColumnName = "nPersonalId")
    private PersonalEntity personal;

    @ManyToOne
    @JoinColumn(name = "nCargoId", referencedColumnName = "nCargoId")
    private CargoEntity cargo;

    @ManyToOne
    @JoinColumn(name = "nMaterialId", referencedColumnName = "nMaterialId")
    private MaterialEntity material;

    @Column(name = "nValorMedida")
    private Double valorMedida;

    @Column(name = "cSufijo")
    private String sufijo;

    @Column(name = "nCosto")
    private Double costo;

    @Column(name = "nTotal")
    private Double total;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @ManyToOne
    @JoinColumn(name = "nUsuarioRegistraId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioRegistra;

    @ManyToOne
    @JoinColumn(name = "nUsuarioModificaId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioModifica;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
