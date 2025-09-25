package org.core.otass.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "AuditoriaLog")
public class AuditoriaLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAuditoriaLogId")
    private Integer id;

    @Column(name = "nEpsId", nullable = false)
    private Integer epsId;

    @Column(name = "cAccion", nullable = false, length = 255)
    private String accion; // Acción realizada: INSERT, UPDATE, DELETE

    @Column(name = "cModulo", nullable = false, length = 255)
    private String modulo; // Módulo afectado

    @Column(name = "cActividad", nullable = false, length = 255)
    private String actividad; // Actividad realizada

    @Column(name = "dFechaFinalizacion", nullable = false)
    private LocalDateTime fechaFinalizacion; // Fecha y hora de finalización de la acción

    @Column(name = "nUsuarioRegistraId", nullable = false)
    private Integer usuarioRegistraId; // Usuario que realizó la acción

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion; // Fecha y hora de creación del log

    // Getters y setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getEpsId() {
        return epsId;
    }

    public void setEpsId(Integer epsId) {
        this.epsId = epsId;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public LocalDateTime getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    public void setFechaFinalizacion(LocalDateTime fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }

    public Integer getUsuarioRegistraId() {
        return usuarioRegistraId;
    }

    public void setUsuarioRegistraId(Integer usuarioRegistraId) {
        this.usuarioRegistraId = usuarioRegistraId;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}