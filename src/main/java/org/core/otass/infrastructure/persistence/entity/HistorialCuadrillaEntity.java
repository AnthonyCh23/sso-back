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
@Table(name = "HistorialCuadrilla")
public class HistorialCuadrillaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nHistorialId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nCuadrillaId", referencedColumnName = "nCuadrillaId")
    private CuadrillaOrdenEntity cuadrilla;

    @ManyToOne
    @JoinColumn(name = "nPersonalId", referencedColumnName = "nPersonalId")
    private PersonalEntity personal;

    @ManyToOne
    @JoinColumn(name = "nIdEps", referencedColumnName = "nEpsId")
    private EpsEntity eps;

    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @Column(name = "bEsEncargado")
    private Boolean esEncargado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "dFechaEliminacion")
    private LocalDateTime fechaEliminacion;

    @Column(name = "cRol")
    private String rol;

}
