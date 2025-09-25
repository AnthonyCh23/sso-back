package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "HistorialEventoOrdentrabajo")
@Schema(description = "Entity de la tabla HistorialEventoOrdentrabajo")
public class HistorialEventoOrdenTrabajoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nHistorialEventoOrdenTrabajoId")
    private Integer id;

    @Column(name = "nOrdenTrabajoId")
    private Integer ordenTrabajoId;

    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @ManyToOne
    @JoinColumn(name = "nEventoId")
    private EventoEntity eventoId;

    @Column(name = "cMotivo")
    private String motivo;

    @Column(name = "nCuadrillaId")
    private Integer cuadrillaId;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "nLatitud")
    private BigDecimal latitud;

    @Column(name = "nLongitud")
    private BigDecimal longitud;
}
