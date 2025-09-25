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
@Table(name = "UsuarioPorPerfil")
public class UsuarioPorPerfilEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nUsuarioPerfilId")
    private Integer usuarioPerfilId;
    @Column(name = "nPerfilId", nullable = false)
    private Integer perfilId;
    @Column(name = "nUsuarioId", nullable = false)
    private Integer usuarioId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nUsuarioId", insertable = false, updatable = false)
    private UsuarioEntity usuario;
    @Column(name = "nSistemaId", nullable = false)
    private Integer sistemaId;
    @Column(name = "nUsuarioRegistraId", nullable = false)
    private Integer usuarioRegistraId;
    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;
    @Column(name = "bEsEliminado", nullable = false)
    private Boolean esEliminado;
    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;
    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
    @Column(name = "nEpsId")
    private Integer epsId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nPerfilId", insertable = false, updatable = false)   
    @com.fasterxml.jackson.annotation.JsonIgnore
    private MenuPorPerfilEntity menuPorPerfil;
}