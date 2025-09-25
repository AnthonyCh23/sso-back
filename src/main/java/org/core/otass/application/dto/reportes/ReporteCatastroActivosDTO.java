package org.core.otass.application.dto.reportes;

import java.time.LocalDateTime;

import org.core.otass.application.util.Constantes;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReporteCatastroActivosDTO {
    private String nroOrden;
    private String activo;
    private LocalDateTime fechaIntervencion;
    private String codigoCatastro;
    private String latitud;
    private String longitud;
    private String direccion;
    private String tipoActivo;
    private String diametro1;
    private String diametro2;
    private String profundidad;
    private String material;
    private String clase;
    private String estado;
    private String nroEmboquillados;
    private String nroVueltaTotales;
    private String nroVueltasAbiertas;
    private String emplazamientos;
    private String operatividad;
    private String presionAguasArriba;
    private String presionAguasAbajo;
    private String longitudActivo;
    private String pavimento;

    public String getFechaIntervencionFormateada() {
        return fechaIntervencion == null ? "-" : fechaIntervencion.format(java.time.format.DateTimeFormatter.ofPattern(Constantes.FORMATO_FECHA_HORA_REPORTE));
    }
}
