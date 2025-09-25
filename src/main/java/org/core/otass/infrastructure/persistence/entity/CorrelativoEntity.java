package org.core.otass.infrastructure.persistence.entity;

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
@Table(name = "Correlativo")
public class CorrelativoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nCorrelativoId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId")
    private EpsEntity eps;

    @ManyToOne
    @JoinColumn(name = "nTipoId", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity tipo;

    @Column(name = "cNumero")
    private String numeroCorrelativo;
}
