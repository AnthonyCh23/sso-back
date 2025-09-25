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
@Table(name = "UsuarioRol")
public class UsuarioRolEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nUsuarioRolId")
    private Integer id;

    @Column(name = "nUsuarioId", nullable = false)
    private Integer usuarioId;

    @Column(name = "nRolId", nullable = false)
    private Integer rolId;

    @Column(name = "nSistemaId")
    private Integer sistemaId;

    @Column(name = "nUsuarioRegistraId", nullable = false)
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId", nullable = false)
    private Integer usuarioModificaId;

    @Column(name = "bEsEliminado", nullable = false)
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion", nullable = false)
    private LocalDateTime fechaModificacion;

    @Column(name = "nActivo", nullable = false)
    private Boolean nActivo;

    @Column(name = "nEpsId")
    private Integer epsId;

    @ManyToOne
    @JoinColumn(name = "nUsuarioId", insertable = false, updatable = false)
    private UsuarioEntity usuario;
}
