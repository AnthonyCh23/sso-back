package org.core.otass.application.dto;

import lombok.Data;
import java.util.Map;

@Data
public class WhatsappArchivoPlantillaRequestDTO {
    private String numeroDestino;
    private String codigoPlantilla;
    private Integer epsId;
    private Integer tipoMensajeId;
    private String fileName;
    private String mimeType;
    private String base64File;
    private Map<String, String> valores; // variables para la plantilla
}
