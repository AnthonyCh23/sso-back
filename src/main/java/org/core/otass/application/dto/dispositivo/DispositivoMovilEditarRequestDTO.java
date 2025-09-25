package org.core.otass.application.dto.dispositivo;

import lombok.Data;

@Data
public class DispositivoMovilEditarRequestDTO {
    private Integer id;
    private String nombre;
    private String imei;
    private String numeroTelefono;
    private String modelo;
    private String sistemaOperativo;
    private String versionApp;
    private Integer estado;
}
