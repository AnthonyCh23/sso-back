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
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "MaestroSeguridad")
public class MaestroSeguridadEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMaestroSeguridadId")
    private Integer maestroSeguridadId;

    @Column(name = "nEpsId")
    private Integer epsId; 

    @Column(name = "nSistemaId")
    private Integer sistemaId;

    @Column(name = "nItem")
    private Integer item;
    
    @Column(name = "cCodigo")
    private String codigo;

    @Column(name = "cNombre")
    private String nombre;

    @Column(name = "cValor")
    private String valor;

    @Column(name = "cDescripcion")
    private String descripcion;

    @Column(name = "nUsuarioRegistroId")
    private Integer usuarioRegistroId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @Column(name = "dFechaRegistro")
    private LocalDateTime fechaRegistro;

    @Column(name = "dFechaModifica")
    private LocalDateTime fechaModifica;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;
}
