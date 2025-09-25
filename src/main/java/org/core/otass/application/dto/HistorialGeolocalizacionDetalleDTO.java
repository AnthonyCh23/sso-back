package org.core.otass.application.dto;

import java.time.LocalDateTime;

public class HistorialGeolocalizacionDetalleDTO {
    private String nroOrden;
    private String georeferenciaOriginal;
    private String georeferenciaCorregida;
    private LocalDateTime fechaRegistro;
    private String comentario;
    private Integer usuarioModificacion;
    private LocalDateTime fechaModificacion;
    private Integer estado;
    private Integer nUsuarioRegistraId; // Nuevo campo
    private String direccion;
    private String referencia;
    private UTMDatosDTO utm;

    // Constructor vacío
    public HistorialGeolocalizacionDetalleDTO() {}

    // Constructor completo
    public HistorialGeolocalizacionDetalleDTO(String nroOrden, String georeferenciaOriginal, String georeferenciaCorregida,
                                              LocalDateTime fechaRegistro, String comentario, String direccion, String referencia,
                                              UTMDatosDTO utm, Integer usuarioModificacion, LocalDateTime fechaModificacion, 
                                              Integer estado, Integer nUsuarioRegistraId) {
        this.nroOrden = nroOrden;
        this.georeferenciaOriginal = georeferenciaOriginal;
        this.georeferenciaCorregida = georeferenciaCorregida;
        this.fechaRegistro = fechaRegistro;
        this.comentario = comentario;
        this.direccion = direccion;
        this.referencia = referencia;
        this.utm = utm;
        this.usuarioModificacion = usuarioModificacion;
        this.fechaModificacion = fechaModificacion;
        this.estado = estado;
        this.nUsuarioRegistraId = nUsuarioRegistraId; // Asignar el nuevo campo
    }

    // Getters y setters
    public String getNroOrden() {
        return nroOrden;
    }

    public void setNroOrden(String nroOrden) {
        this.nroOrden = nroOrden;
    }

    public String getGeoreferenciaOriginal() {
        return georeferenciaOriginal;
    }

    public void setGeoreferenciaOriginal(String georeferenciaOriginal) {
        this.georeferenciaOriginal = georeferenciaOriginal;
    }

    public String getGeoreferenciaCorregida() {
        return georeferenciaCorregida;
    }

    public void setGeoreferenciaCorregida(String georeferenciaCorregida) {
        this.georeferenciaCorregida = georeferenciaCorregida;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public UTMDatosDTO getUtm() {
        return utm;
    }

    public void setUtm(UTMDatosDTO utm) {
        this.utm = utm;
    }

    public Integer getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(Integer usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public Integer getNUsuarioRegistraId() {
        return nUsuarioRegistraId;
    }

    public void setNUsuarioRegistraId(Integer nUsuarioRegistraId) {
        this.nUsuarioRegistraId = nUsuarioRegistraId;
    }
}
