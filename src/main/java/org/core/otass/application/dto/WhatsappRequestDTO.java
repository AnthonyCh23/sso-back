package org.core.otass.application.dto;

public class WhatsappRequestDTO {
    private String numeroDestino;
    private String mensaje;

    // Getters y setters
    public String getNumeroDestino() {
        return numeroDestino;
    }
    public void setNumeroDestino(String numeroDestino) {
        this.numeroDestino = numeroDestino;
    }
    public String getMensaje() {
        return mensaje;
    }
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
