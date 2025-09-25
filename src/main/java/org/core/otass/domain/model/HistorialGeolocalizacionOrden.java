package org.core.otass.domain.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "HistorialGeolocalizacionOrden")
public class HistorialGeolocalizacionOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nHistorialGeolocalizacionOrdenId")
    private Integer id;

    @Column(name = "nOrdenTrabajoId", nullable = false)
    private Integer ordenTrabajoId;

    @Column(name = "nUsuarioRegistraId", nullable = false)
    private Integer usuarioRegistraId;

    @Column(name = "nLatitud", nullable = false)
    private BigDecimal latitud;

    @Column(name = "nLongitud", nullable = false)
    private BigDecimal longitud;

    @Column(name = "cComentarioCaptura", nullable = true)
    private String comentarioCaptura;

    @Column(name = "cComentarioActualizacion", nullable = true)
    private String comentarioActualizacion;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "nEstadoId", nullable = false)
    private Integer estadoId;

    @Column(name = "nUsuarioModificaId", nullable = false)
    private Integer nUsuarioModificaId;
    
    @Column(name = "bEsEliminado", nullable = false)
    private Boolean esEliminado;

    @Column(name = "dFechaModificacion", nullable = false)
    private LocalDateTime fechaModificacion;

    @Column(name = "nEpsId", nullable = false)
    private Integer nEpsId;

    // Getters y setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOrdenTrabajoId() {
        return ordenTrabajoId;
    }

    public void setOrdenTrabajoId(Integer ordenTrabajoId) {
        this.ordenTrabajoId = ordenTrabajoId;
    }

    public Integer getUsuarioRegistraId() {
        return usuarioRegistraId;
    }

    public void setUsuarioRegistraId(Integer usuarioRegistraId) {
        this.usuarioRegistraId = usuarioRegistraId;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
    }

    public String getComentarioCaptura() {
        return comentarioCaptura;
    }

    public void setComentarioCaptura(String comentarioCaptura) {
        this.comentarioCaptura = comentarioCaptura;
    }

    public String getComentarioActualizacion() {
        return comentarioActualizacion;
    }

    public void setComentarioActualizacion(String comentarioActualizacion) {
        this.comentarioActualizacion = comentarioActualizacion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Integer getEstadoId() {
        return estadoId;
    }

    public void setEstadoId(Integer estadoId) {
        this.estadoId = estadoId;
    }

    public Integer getUsuarioModificacion() {
        return nUsuarioModificaId;
    }

    public void setUsuarioModificacion(Integer nUsuarioModificaId) {
        this.nUsuarioModificaId = nUsuarioModificaId;
    }

    public Boolean getEsEliminado() {
        return esEliminado;
    }

    public void setEsEliminado(Boolean esEliminado) {
        this.esEliminado = esEliminado;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }
    public Integer getEpsId() {
        return nEpsId;
    }

    public void setEpsId(Integer nEpsId) {
        this.nEpsId = nEpsId;
    }
}
