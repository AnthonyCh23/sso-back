package org.core.otass.application.dto;

import lombok.Data;

@Data
public class InfoClienteResponseDTO {
    private String conexion;
    private String cliente;
    private String circuito;
    private String grupoFacturacion;
    private String situacion;
    private String estado;
    private Double saldo;
    private String direccion;
    private String distrito;
    private String nromed;
    private Double latitud;
    private Double longitud;
    private String ubigeo;
    
}
