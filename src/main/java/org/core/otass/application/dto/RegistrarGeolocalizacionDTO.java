package org.core.otass.application.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

public class RegistrarGeolocalizacionDTO {
     @JsonProperty("ordenTrabajoId")
    @Schema(description = "ID de la orden de trabajo", example = "123")
    private Integer nOrdenTrabajoId;

    @JsonProperty("usuarioRegistraId")
    @Schema(description = "ID del usuario que registra la ubicación", example = "456")
    private Integer nUsuarioRegistraId;

    @JsonProperty("latitud")
    @Schema(description = "Latitud de la ubicación capturada", example = "-12.0453")
    private BigDecimal nLatitud;

    @JsonProperty("longitud")
    @Schema(description = "Longitud de la ubicación capturada", example = "-77.0311")
    private BigDecimal nLongitud;

    @JsonProperty("comentarioCaptura")
    @Schema(description = "Comentario opcional de quien capturó la geolocalización", example = "Cerca al pozo 7")
    private String cComentarioCaptura;

    @JsonProperty("EpsId")
    @Schema(description = "ID de la EPS", example = "1")  
    private Integer nEpsId;  

    // Getters y setters
    public Integer getnOrdenTrabajoId() {
        return nOrdenTrabajoId;
    }

    public void setnOrdenTrabajoId(Integer nOrdenTrabajoId) {
        this.nOrdenTrabajoId = nOrdenTrabajoId;
    }

    public Integer getnUsuarioRegistraId() {
        return nUsuarioRegistraId;
    }

    public void setnUsuarioRegistraId(Integer nUsuarioRegistraId) {
        this.nUsuarioRegistraId = nUsuarioRegistraId;
    }

    public BigDecimal getnLatitud() {
        return nLatitud;
    }

    public void setnLatitud(BigDecimal nLatitud) {
        this.nLatitud = nLatitud;
    }

    public BigDecimal getnLongitud() {
        return nLongitud;
    }

    public void setnLongitud(BigDecimal nLongitud) {
        this.nLongitud = nLongitud;
    }

    public String getcComentarioCaptura() {
        return cComentarioCaptura;
    }

    public void setcComentarioCaptura(String cComentarioCaptura) {
        this.cComentarioCaptura = cComentarioCaptura;
    }

    public Integer getnEpsId() {
        return nEpsId;
    }
    public void setnEpsId(Integer nEpsId) {
        this.nEpsId = nEpsId;
    }
}
