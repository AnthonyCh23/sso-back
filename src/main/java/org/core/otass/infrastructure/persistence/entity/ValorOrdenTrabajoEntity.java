package org.core.otass.infrastructure.persistence.entity;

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

import java.time.LocalDateTime;

import jakarta.persistence.Column;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Entity
@Table(name = "ValorOrdenTrabajo")
public class ValorOrdenTrabajoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nValorOrdenId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId")
    private EpsEntity eps;

    @ManyToOne
    @JoinColumn(name = "nOrdenTrabajoId", referencedColumnName = "nOrdenTrabajoId")
    private OrdenTrabajoEntity ordenTrabajo;

    @Column(name = "nCostoRH")
    private Double costoRH;

    @Column(name = "nCostoRQ")
    private Double costoRQ;

    @Column(name = "nCostoMT")
    private Double costoMT;

    @Column(name = "nTotal")
    private Double total;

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

    @Column(name = "bEsCerrado")
    private Boolean esCerrado;
}