package org.core.otass.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "MaestroPregunta")
public class MaestroPreguntaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nTipoPreguntaId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId")
    private EpsEntity epsId;

    @Column(name = "cNombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "cCodigo", length = 4, nullable = false)
    private String codigo;

    @Column(name = "cDescripcion", length = 50, nullable = false)
    private String descripcion;

    @Column(name = "cIdentificador", length = 10, nullable = false)
    private String identificador;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    // Relación recursiva para nCampoTipoPreguntaId
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nCampoTipoPreguntaId")
    private MaestroPreguntaEntity campoTipoPregunta;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
