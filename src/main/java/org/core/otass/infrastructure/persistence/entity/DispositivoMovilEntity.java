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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "DispositivoMovil")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DispositivoMovilEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nDispositivoMovilId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nEpsId", referencedColumnName = "nEpsId", nullable = false)
    private EpsEntity eps;

    @Column(name = "cNombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "cImei", length = 25, unique = true)
    private String imei;

    @Column(name = "cNumeroTelefono", length = 12)
    private String numeroTelefono;

    @Column(name = "cModelo", length = 150)
    private String modelo;

    @Column(name = "cSistemaOperativo", length = 150)
    private String sistemaOperativo;

    @Column(name = "cVersionApp", length = 100)
    private String versionApp;

    @ManyToOne
    @JoinColumn(name = "nEstadoDispositivoMovilId", referencedColumnName = "nMaestroEstadoId")
    private MaestroEstadoEntity estado;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
