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
@Table(name = "OrdenTrabajoCuadrilla")
public class OrdenTrabajoCuadrillaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nOrdenTrabajoCuadrillaId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nOrdenTrabajoId", referencedColumnName = "nOrdenTrabajoId")
    private OrdenTrabajoEntity ordenTrabajo;

    @ManyToOne
    @JoinColumn(name = "nCuadrillaId", referencedColumnName = "nCuadrillaId")
    private CuadrillaOrdenEntity cuadrilla;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "cInformacionComplementaria")
    private String informacionComplementaria;

    @Column(name = "bEsEnvioWssp")
    private Boolean esEnvioWssp;

    @Column(name = "cNroCelular")
    private String nroCelular;

    @Column(name = "nFormatoId")
    private Integer formatoId;

    @Column(name = "cMensajeWssp")
    private String mensajeWssp;

    @Column(name = "nUsuarioCreacionId")
    private Integer usuarioCreacionId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "bEsActual")
    private Boolean esActual;

    @Column(name = "dFechaProgramacion")
    private LocalDateTime fechaProgramacion;

}
