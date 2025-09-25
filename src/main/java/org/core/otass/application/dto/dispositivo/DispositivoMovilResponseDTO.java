package org.core.otass.application.dto.dispositivo;

import lombok.Data;

@Data
public class DispositivoMovilResponseDTO {
    private Integer id;
    private String nombre;
    private String imei;
    private String modelo;
    private String sistemaOperativo;
    private String numeroTelefono;
}
