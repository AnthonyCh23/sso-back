package org.core.otass.application.dto.valorizacion;

import java.time.LocalDateTime;
import org.core.otass.application.util.Constantes;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReporteValorOrdenDetalleDTO {
    private Integer valoracionId;
    private String nroOrden;
    private String nroConexion;
    private String cliente;
    private String direccion;
    private String servicio;
    private LocalDateTime fechaRegistro;
    private String tipoRecurso;
    private String recurso;
    private Double cantidad;
    private Double valorUnitario;
    private Double valorTotal;

    public String getfechaRegistroStr() {
        return fechaRegistro == null ? "" : fechaRegistro.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }
}
