package org.core.otass.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "RespuestaFormulario")
public class RespuestaFormularioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nRespuestaFormularioId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nOrdenTrabajoId")
    private OrdenTrabajoEntity ordenTrabajo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nFormularioId")
    private FormularioEntity formulario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nPreguntaId")
    private PreguntaEntity pregunta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nAlternativaId")
    private AlternativaEntity alternativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nCuadrillaId")
    private CuadrillaOrdenEntity cuadrilla;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nUsuarioRegistraId")
    private UsuarioEntity usuarioRegistra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nUsuarioModificaId")
    private UsuarioEntity usuarioModifica;

    @Lob
    @Column(name = "cValor")
    private String valor;

    @Column(name = "bCompleto")
    private Boolean completo;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;
}
