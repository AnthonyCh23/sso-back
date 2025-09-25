package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

@Table(name = "Menu")
public class MenuEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMenuId")
    private Integer id;

    @Column(name = "nEpsId")
    private Integer epsId;

    @Column(name = "nSistemaId")
    private Integer sistemaId;

    @Column(name = "cNombre")
    private String nombre;

    @Column(name = "cIcono")
    private String icono;

    @Column(name = "cUrl")
    private String url;

    @Column(name = "nOrden")
    private Integer orden;

    @Column(name = "nNivel")
    private Integer nivel;

    @Column(name = "nMenuParentId")
    private Integer menuPadreId;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
    
    @Column(name = "bEsCabecera")
    private Boolean esCabecera;

    @ManyToOne
    @JoinColumn(name = "nMenuParentId",referencedColumnName = "nMenuId",insertable = false, updatable = false )
    private MenuEntity menuPadre;


    @OneToMany(mappedBy = "menu")
      private List<MenuPorPerfilEntity> menuporPerfil;
}
