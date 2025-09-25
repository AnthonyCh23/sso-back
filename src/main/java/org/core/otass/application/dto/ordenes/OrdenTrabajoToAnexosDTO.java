package org.core.otass.application.dto.ordenes;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdenTrabajoToAnexosDTO {
    private String numeroOrden;
    private Integer epsId;
    private String nombreSolicitante;
    private String numeroDocumento;
    private String direccion;
    private String distrito;
    private String telefonoResidencial;
    private String correoElectronico;
    private String provincia;
    private String numeroCelular;
    private String circuito;
    private String numeroConexion;
    private String nombreCliente;
    private LocalDateTime momentoRegistro;
    private String informacionSolicitud;
    private String formato;
    private String servicio;
    private String modalidadAtencion;
    private String numeroMedidor;
    private String recepcionadoPor;
}
