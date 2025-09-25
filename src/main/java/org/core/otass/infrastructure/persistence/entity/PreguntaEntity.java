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
@Table(name = "Pregunta")
public class PreguntaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nPreguntaId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nSeccionId")
    private SeccionEntity seccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nFormularioId")
    private FormularioEntity formulario;

    @Column(name = "cNombre", length = 520, nullable = false)
    private String nombre;

    @Column(name = "bObligatorio")
    private Boolean obligatorio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nTipoPreguntaId")
    private MaestroPreguntaEntity tipoPregunta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nTipoCampoId")
    private MaestroPreguntaEntity tipoCampo;

    @Column(name = "bHabilitaSubPregunta")
    private Boolean habilitaSubPregunta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nPreguntaParentId")
    private PreguntaEntity preguntaParent;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "nOrden")
    private Integer orden;

    @Column(name = "cCategoria")
    private String categoria;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AlternativaEntity> alternativas = new ArrayList<>();

    public void setAlternativas(List<AlternativaEntity> alternativas) {
        this.alternativas = alternativas;
    }
}
