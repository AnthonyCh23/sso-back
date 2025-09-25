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

@Entity
@Table(name = "Icono")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class IconoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nIconoId")
    private Integer id;

    @Column(name = "nEpsId", nullable = false)
    private Integer epsId;

    @Column(name = "cNombre", length = 150)
    private String nombre;

    @Column(name = "cCodigo", length = 4)
    private String codigo;

    @Column(name = "cLink", length = 255)
    private String link;

    @Column(name = "cDescripcion", length = 250)
    private String descripcion;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    public IconoEntity(Integer id) {
        this.id = id;
    }
}
