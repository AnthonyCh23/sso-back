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

@Table(name = "MenuPorPerfil")
public class MenuPorPerfilEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMenuPerfilId")
    private Integer id;

    @Column(name = "nPerfilId")
    private Integer perfilId;

    @Column(name = "nSistemaId")
    private Integer sistemaId;

    @Column(name = "nMenuId")
    private Integer menuId;

    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioReg;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioMod;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;


    @ManyToOne
    @JoinColumn(name = "nMenuId" , insertable = false, updatable = false  )
    private MenuEntity menu;
}
