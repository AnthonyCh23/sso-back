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
@Table(name = "AuditoriaSeguridadLog")
public class AuditoriaSeguridadLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAuditoriaLogId")
    private Integer id;

    @Column(name = "nEpsId", nullable = false)
    private Integer epsId;

    @ManyToOne
    @JoinColumn(name = "nAccion", referencedColumnName = "nMaestroSeguridadId")
    private MaestroSeguridadEntity accion;

    @ManyToOne
    @JoinColumn(name = "nModulo", referencedColumnName = "nMaestroSeguridadId")
    private MaestroSeguridadEntity modulo;

    @Column(name = "cActividad", nullable = false, length = 255)
    private String actividad;

    @Column(name = "dFechaFinalizacion")
    private LocalDateTime fechaFinalizacion;

    @ManyToOne
    @JoinColumn(name = "nUsuarioRegistraId", referencedColumnName = "nUsuarioId")
    private UsuarioEntity usuarioRegistra;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "cIP", nullable = false, length = 50)
    private String ip;

    @Column(name = "cIMEI", length = 100)
    private String imei;
    
    @Column(name = "cNavegador", length = 255)
    private String navegador;

    @Column(name = "cObservacion", nullable = false, length = 255)
    private String observacion;

    @Column(name = "cValorAnterior", length = 1024)
    private String valorAnterior;

    @Column(name = "cValorActual", length = 1024)
    private String valorNuevo;
}
