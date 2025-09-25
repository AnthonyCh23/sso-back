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
@Table(name = "ModoServicio")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ModoServicioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nModoServicioId")
    private Integer id;

    @Column(name = "nEpsId", nullable = false)
    private Integer epsId;

    @Column(name = "cNombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "cCodigo", nullable = false, length = 10)
    private String codigo;

    @Column(name = "cDescripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
