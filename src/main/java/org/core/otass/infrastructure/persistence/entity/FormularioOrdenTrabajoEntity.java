package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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
@Table(name = "FormularioOrdenTrabajo")
public class FormularioOrdenTrabajoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nFormularioOrdenTrabajoId")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nFormularioId", referencedColumnName = "nFormularioId", nullable = false)
    private FormularioEntity formulario;

    @Column(name = "nTipoActividadId", nullable = false)
    private Integer tipoActividadId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nTipoOrdenTrabajoId", referencedColumnName = "nTipoServicioId", nullable = false)
    private TipoServicioEntity tipoOrdenTrabajo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nUsuarioRegistraId", referencedColumnName = "nUsuarioId", nullable = false)
    private UsuarioEntity usuarioRegistraId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nUsuarioModificaId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioModificaId;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nOrdenTrabajoId", referencedColumnName = "nOrdenTrabajoId", nullable = false)
    private OrdenTrabajoEntity ordenTrabajo;

    @Column(name = "nEstado")
    private Integer estado;
}
