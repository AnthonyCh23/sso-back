package org.core.otass.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "adjuntoRespuestaPreguntaFormulario")
public class AdjuntoRespuestaPreguntaFormularioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAdjuntoRespuestaPreguntaFormularioId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nRespuestaFormularioId")
    private RespuestaFormularioEntity respuestaFormulario;

    @Column(name = "cFormato", length = 4)
    private String formato;

    @Column(name = "cArchivo", length = 100)
    private String archivo;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "cnombreOriginaArchivo", length = 100)
    private String nombreOriginalArchivo;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;
}
