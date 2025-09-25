package org.core.otass.application.dto;

public class SuccessPerfilResponseDTO {
    
    private String mensaje;
    private String base64;

    // Constructor vacío requerido por Spring/Jackson
    public SuccessPerfilResponseDTO() {
    }

    // Constructor completo
    public SuccessPerfilResponseDTO(String mensaje, String base64) {
        this.mensaje = mensaje;
        this.base64 = base64;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getBase64() {
        return base64;
    }

    public void setBase64(String base64) {
        this.base64 = base64;
    }
}
