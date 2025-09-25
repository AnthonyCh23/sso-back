package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

@Table(name = "Perfil")
public class PerfilEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nPerfilId")
    private Integer id;
 
    @Column(name = "cNombre")
    private String nombre;
 
    @Column(name = "cDescripcion", nullable = false)
    private String descripcion;
 
    @Column(name = "cAbreviatura", nullable = false)
    private String abreviatura;
 
    @Column(name = "nSistemaId", nullable = false)
    private Integer sistemaId;
 
    @Column(name = "nUsuarioRegistraId", nullable = false)
    private Integer nUsuReg;

    @Column(name = "nUsuarioModificaId")
    private Integer nUsuMod;

    @Column(name = "dFechaCreacion")
    private LocalDateTime dFechaRegistro;

    @Column(name = "dFechaModificacion")
    private LocalDateTime dFechaModificacion;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "nEpsId")
    private Integer epsId;
}