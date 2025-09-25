package org.core.otass.infrastructure.persistence.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "TipoActividad")
@Schema(description = "Entidad que representa el tipo de actividad")
public class TipoActividadEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nTipoActividadId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cCodigo", nullable = false, length = 4)
    private String codigo;

    @Column(name = "cNombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "cDescripcion", length = 150)
    private String descripcion;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @OneToMany(mappedBy = "tipoActividad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ActividadEntity> actividades;

    public TipoActividadEntity(Integer id) {
        this.id = id;
    }

}
