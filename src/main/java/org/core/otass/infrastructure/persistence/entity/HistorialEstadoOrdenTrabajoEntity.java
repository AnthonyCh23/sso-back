package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "HistorialEstadoOrdentrabajo")
@Schema(description = "Entidad que representa el historial de cambios de estado en órdenes de trabajo")
public class HistorialEstadoOrdenTrabajoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nHistorialEstadoOrdenTrabajoId")
    @Schema(description = "ID único del historial", example = "4")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nOrdenTrabajoId", referencedColumnName = "nOrdenTrabajoId")
    @Schema(description = "ID de la orden de trabajo", example = "3")
    private OrdenTrabajoEntity ordenTrabajo;

    @ManyToOne
    @JoinColumn(name = "nEstadoOrdenAnteriorId", referencedColumnName = "nMaestroEstadoId")
    @Schema(description = "ID del estado anterior", example = "1")
    private MaestroEstadoEntity estadoOrdenAnterior;

    @ManyToOne
    @JoinColumn(name = "nEstadoOrdenNuevoId", referencedColumnName = "nMaestroEstadoId")
    @Schema(description = "ID del nuevo estado", example = "2")
    private MaestroEstadoEntity estadoOrdenNuevo;

    @Column(name = "nUsuarioRegistraId")
    @Schema(description = "ID del usuario que registra", example = "NULL")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    @Schema(description = "ID del usuario que modifica", example = "NULL")
    private Integer usuarioModificaId;

    @Column(name = "cMotivo")
    @Schema(description = "Motivo del cambio", example = "Cambio de estado")
    private String motivo;

    @ManyToOne
    @JoinColumn(name = "nCuadrillaId", referencedColumnName = "nCuadrillaId")
    @Schema(description = "ID de la cuadrilla asociada", example = "1")
    private CuadrillaOrdenEntity cuadrilla;

    @Column(name = "dFechaCreacion")
    @Schema(description = "Fecha de creación del registro", example = "2025-04-14T17:28:24.527")
    private LocalDateTime fechaCreacion;

    @Column(name = "nLatitud")
    @Schema(description = "Latitud de ubicación", example = "-12.0464")
    private BigDecimal latitud;

    @Column(name = "nLongitud")
    @Schema(description = "Longitud de ubicación", example = "-77.0428")
    private BigDecimal longitud;
    
    @Column(name = "nLinea")
    @Schema(description = "Correlativo de historia de misma orden", example = "1")
    private Integer linea;
}
