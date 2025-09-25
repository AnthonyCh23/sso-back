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
@Table(name = "Programacion")
@Schema(description = "Entidad que representa una programación de mantenimiento")
public class ProgramacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nProgramacionId")
    private Integer id;

    @Column(name = "nTipoMantenimientoId")
    private Integer tipoMantenimiento;

    @Column(name = "cDireccion", length = 255)
    private String direccion;

    @Column(name = "dFechaInicio")
    private LocalDateTime fechaInicio;

    @Column(name = "dFechaFin")
    private LocalDateTime fechaFin;

    @ManyToOne
    @JoinColumn(name = "nMantenimientoId", referencedColumnName = "nMantenimientoId")
    private MantenimientoEntity mantenimiento;

    @ManyToOne
    @JoinColumn(name = "nTipoActividadId", referencedColumnName = "nTipoActividadId")
    private TipoActividadEntity tipoActividad;

    @Column(name = "cNroOrdenTrabajo", length = 12)
    private String numeroOrdenTrabajo;

    @Column(name = "nPlacaId")
    private Integer placaId;

    @Column(name = "nCuadrillaId")
    private Integer cuadrillaId;

    @Column(name = "nUsuarioRegistraId")
    private Integer usuarioRegistraId;

    @Column(name = "nUsuarioModificaId")
    private Integer usuarioModificaId;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
    
}
