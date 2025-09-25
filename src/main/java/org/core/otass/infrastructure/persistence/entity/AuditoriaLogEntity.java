package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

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

@Getter
@Setter
@Entity
@Table(name = "AuditoriaLog")
public class AuditoriaLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAuditoriaLogId")
    private Integer id;

    @Column(name = "nEpsId", nullable = false)
    private Integer epsId;

    @ManyToOne
    @JoinColumn(name = "cAccion", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity accion; // Acción realizada: INSERT, UPDATE, DELETE

    @ManyToOne
    @JoinColumn(name = "cModulo", referencedColumnName = "nMaestroTipoId")
    private MaestroTipoEntity modulo; // Módulo afectado

    @Column(name = "cActividad", nullable = false, length = 255)
    private String actividad; // Actividad realizada

    @Column(name = "dFechaFinalizacion")
    private LocalDateTime fechaFinalizacion; // Fecha y hora de finalización de la acción

    @ManyToOne
    @JoinColumn(name = "nUsuarioRegistraId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioRegistra; // Usuario que realizó la acción

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion; // Fecha y hora de creación del log

    @Column(name = "cIP", nullable = false, length = 50)
    private String ip;

    @Column(name = "cIMEI", length = 100)
    private String imei;
    
    @Column(name = "cNavegador", length = 255)
    private String navegador; // Navegador utilizado para la acción

    @Column(name = "cObservacion", nullable = false, length = 255)
    private String observacion;

    @Column(name = "cValorAnterior", length = 1024)
    // Valor anterior del campo modificado, si aplica
    private String valorAnterior;

    @Column(name = "cValorActual", length = 1024)
    // Valor nuevo del campo modificado, si aplica
    private String valorNuevo;

}
