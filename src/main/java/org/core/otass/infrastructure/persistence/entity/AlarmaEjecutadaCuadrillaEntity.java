package org.core.otass.infrastructure.persistence.entity;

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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Entity
@Table(name = "AlarmaEjecutadaCuadrilla")
@Schema(description = "Entidad AlarmaEjecutadaCuadrilla que representa las relaciones entre alarmas y cuadrillas")
public class AlarmaEjecutadaCuadrillaEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAlarmaCuadrillaId")
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "nCuadrillaId", referencedColumnName = "nCuadrillaId")
    private CuadrillaOrdenEntity cuadrilla;

    @ManyToOne
    @JoinColumn(name = "nOrdenTrabajoId", referencedColumnName = "nOrdenTrabajoId")
    private OrdenTrabajoEntity ordenTrabajo;

    @ManyToOne
    @JoinColumn(name = "nAlarmaId", referencedColumnName = "nAlarmaId")
    private AlarmaEntity alarma;

    @Column(name = "dHoraActivacion")
    private LocalDateTime horaActivacion;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @ManyToOne
    @JoinColumn(name = "nEstadoId", referencedColumnName = "nMaestroEstadoId")
    private MaestroEstadoEntity estado;

    @Column(name = "dFechaCorreccion")
    private LocalDateTime fechaCorrecion;

    @Column(name = "cAccionCorrectiva")
    private String accionesCorrectivas;

    @Column(name = "bMantenerPantalla")
    private boolean mantenerPantalla;
    
    @Column(name = "dFechaVisualizacion")
    private LocalDateTime fechaVisualizacion;

    @ManyToOne
    @JoinColumn(name = "nUsuarioVisualizaId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioVisualiza;

    @ManyToOne
    @JoinColumn(name = "nUsuarioCorrectivaId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioCorrectiva;
}
