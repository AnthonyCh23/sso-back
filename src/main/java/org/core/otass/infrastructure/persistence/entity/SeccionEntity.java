package org.core.otass.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Seccion")
public class SeccionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nSeccionId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nFormularioId")
    private FormularioEntity formulario;

    @Column(name = "cNombre", length = 255, nullable = false)
    private String nombre;

    @Column(name = "nOrden")
    private Integer orden;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "nNivel")
    private Integer nivel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nNivelSeccionId")
    private SeccionEntity seccionNivel;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    public SeccionEntity(Integer id) {
    this.id = id;
    }

    @OneToMany(mappedBy = "seccion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PreguntaEntity> preguntas = new ArrayList<>();

    public void setPreguntas(List<PreguntaEntity> preguntas) {
        this.preguntas = preguntas;
    }
}
