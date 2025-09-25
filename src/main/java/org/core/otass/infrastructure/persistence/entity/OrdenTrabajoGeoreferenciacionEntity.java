package org.core.otass.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "OrdenTrabajo")
public class OrdenTrabajoGeoreferenciacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nOrdenTrabajoId")
    private Integer idOrdenTrabajo;

    @Column(name = "nLatitud")
    private BigDecimal latitud;

    @Column(name = "nLongitud")
    private BigDecimal longitud;

    @Column(name = "gUbicacionReferencia", columnDefinition = "geometry")
    private String ubicacionReferencia;

    @Column(name = "cReferencia")
    private String referencia;

    @Column(name = "cDatosComplementariosDireccion")
    private String datosComplementariosDireccion;

    // Getters y setters
    public Integer getIdOrdenTrabajo() {
        return idOrdenTrabajo;
    }

    public void setIdOrdenTrabajo(Integer idOrdenTrabajo) {
        this.idOrdenTrabajo = idOrdenTrabajo;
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

    public String getUbicacionReferencia() {
        return ubicacionReferencia;
    }

    public void setUbicacionReferencia(String ubicacionReferencia) {
        this.ubicacionReferencia = ubicacionReferencia;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getDatosComplementariosDireccion() {
        return datosComplementariosDireccion;
    }

    public void setDatosComplementariosDireccion(String datosComplementariosDireccion) {
        this.datosComplementariosDireccion = datosComplementariosDireccion;
    }
}
