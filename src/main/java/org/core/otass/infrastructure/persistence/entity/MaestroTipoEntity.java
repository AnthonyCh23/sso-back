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
@Table(name = "MaestroTipo")
public class MaestroTipoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMaestroTipoId")
    private Integer id;

    @Column(name = "nEpsId")
    private Integer epsId;

    @Column(name = "cNombre")
    private String nombre;

    @Column(name = "cCodigo", nullable = false, length = 255)
    private String codigo;

    @Column(name = "cIdentificador")
    private String identificador;

    @Column(name = "cDescripcion")
    private String descripcion;

    @ManyToOne
    @JoinColumn(name = "nIconoId", referencedColumnName = "nIconoId")
    private IconoEntity icono;

    @ManyToOne
    @JoinColumn(name = "nColorId", referencedColumnName = "nColorId")
    private ColorEntity colorId;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    public MaestroTipoEntity(Integer id) {
        this.id = id;
    }

}
