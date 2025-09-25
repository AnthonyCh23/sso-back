package org.core.otass.application.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReporteCierreOrdenDTO {
    private String numeroOrden;
    private String numeroConexion;
    private String servicio;
    private String fechaFinalizacion;
    private String cuadrilla;
    private String supervisor;
    private String ordenCerrada; // "Sí" o "No"
    private String cerradaPor;   // usuarioModificaNombre
    private String comentarios;  // comentarioCierre
    
}
