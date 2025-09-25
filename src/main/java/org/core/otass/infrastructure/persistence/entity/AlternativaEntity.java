package org.core.otass.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Alternativa")
public class AlternativaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAlternativaId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nPreguntaId")
    private PreguntaEntity pregunta;

    @Column(name = "cEtiqueta", length = 255, nullable = false)
    private String etiqueta;

    @Column(name = "cNombre", length = 520, nullable = false)
    private String nombre;

    @Column(name = "bObligatorio")
    private Boolean obligatorio;

    @Column(name = "bHabilitaInput")
    private Boolean habilitaInput;

    @Column(name = "bHabilitaOtraAlternativa")
    private Boolean habilitaOtraAlternativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nTipoCampoId")
    private MaestroTipoEntity tipoCampo;

    @Column(name = "bEsOtro")
    private Boolean esOtro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nAlternativaParentId")
    private AlternativaEntity alternativaParent;

    @Column(name = "nOrden", nullable = false)
    private Integer orden;

    @Column(name = "nLongitudMin")
    private Integer longitudMin;

    @Column(name = "nLongitudMax")
    private Integer longitudMax;

    @Column(name = "bActivaOtro")
    private Boolean activaOtro;

    @Column(name = "cAyuda", columnDefinition = "text")
    private String ayuda;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    public void setEsEliminadoTrue() {
        this.esEliminado = true;
    }
}
