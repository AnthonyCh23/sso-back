package org.core.otass.application.dto;

public class WhatsappMediaRequestDTO {
    private String numeroDestino;
    private String caption;
    private String fileName;
    private String mimeType;
    private String base64File;

    // Getters y setters
    public String getNumeroDestino() { return numeroDestino; }
    public void setNumeroDestino(String numeroDestino) { this.numeroDestino = numeroDestino; }
    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public String getBase64File() { return base64File; }
    public void setBase64File(String base64File) { this.base64File = base64File; }
}
