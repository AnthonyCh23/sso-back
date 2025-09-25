package org.core.otass.application.dto;

import java.time.LocalDateTime;

public class GeoreferenciacionListadoDTO {
    private Integer id;
    private String nroOrden;
    private Integer tipoOrden;
    private String ubicacionCapturada;
    private LocalDateTime fechaCaptura;
    private Integer estado;
    private String estadoDescripcion;
    private String tipoOrdenDescripcion;
    private String colorEstado;

    public GeoreferenciacionListadoDTO(Integer id, String nroOrden, Integer tipoOrden, String ubicacionCapturada, LocalDateTime fechaCaptura, Integer estado, String estadoDescripcion, String tipoOrdenDescripcion, String colorEstado) {
        this.id = id;
        this.nroOrden = nroOrden;
        this.tipoOrden = tipoOrden;
        this.ubicacionCapturada = ubicacionCapturada;
        this.fechaCaptura = fechaCaptura;
        this.estado = estado;
        this.estadoDescripcion = estadoDescripcion;
        this.tipoOrdenDescripcion = tipoOrdenDescripcion;
        this.colorEstado = colorEstado;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    // Getters y setters
    public String getNroOrden() {
        return nroOrden;
    }

    public void setNroOrden(String nroOrden) {
        this.nroOrden = nroOrden;
    }

    public Integer getTipoOrden() {
        return tipoOrden;
    }

    public void setTipoOrden(Integer tipoOrden) {
        this.tipoOrden = tipoOrden;
    }

    public String getUbicacionCapturada() {
        return ubicacionCapturada;
    }

    public void setUbicacionCapturada(String ubicacionCapturada) {
        this.ubicacionCapturada = ubicacionCapturada;
    }

    public LocalDateTime getFechaCaptura() {
        return fechaCaptura;
    }

    public void setFechaCaptura(LocalDateTime fechaCaptura) {
        this.fechaCaptura = fechaCaptura;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
    
    public String getEstadoDescripcion() {
        return estadoDescripcion;
    }
    public void setEstadoDescripcion(String estadoDescripcion) {
        this.estadoDescripcion = estadoDescripcion;
    }
    public String getTipoOrdenDescripcion() {
        return tipoOrdenDescripcion;
    }
    public void setTipoOrdenDescripcion(String tipoOrdenDescripcion) {
        this.tipoOrdenDescripcion = tipoOrdenDescripcion;
    }

    public String getColorEstado() {
        return colorEstado;
    }
    public void setColorEstado(String colorEstado) {
        this.colorEstado = colorEstado;

    }
    
}
