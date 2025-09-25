package org.core.otass.application.dto.ordenes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdenTrabajoReferenciaDTO {
    private Integer id;
    private String numeroOrden;
    private String numeroConexion;
    private String tipoOrden;
    private String usuarioReporta;
    private String direccion;
}
