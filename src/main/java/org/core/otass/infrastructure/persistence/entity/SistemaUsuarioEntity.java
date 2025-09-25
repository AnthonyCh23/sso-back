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
@Table(name = "SistemaPorUsuario")

public class SistemaUsuarioEntity {

//todos los campos

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nEpsUsuarioId")
    private Integer id;

 
    @Column(name = "nEpsId")
    private Integer epsId;
    
    @ManyToOne
    @JoinColumn(name = "nEpsId", insertable = false, updatable = false )
    private EpsPorUsuarioEntity eps;

    @Column(name = "nSistemaId")
    private Integer sistemaId;

    @ManyToOne
    @JoinColumn(name = "nSistemaId", insertable = false, updatable = false)
    private SistemaEntity sistema;

    @Column(name = "nUsuarioId")
    private Integer usuarioId;  

    @ManyToOne
    @JoinColumn(name = "nUsuarioId", insertable = false, updatable = false)
    private UsuarioEntity usuario;

    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioRegistraId;  

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;  

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

}
