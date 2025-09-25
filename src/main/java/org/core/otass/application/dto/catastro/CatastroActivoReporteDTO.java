package org.core.otass.application.dto.catastro;

import lombok.Data;

@Data
public class CatastroActivoReporteDTO {
    private String nroOrden;         // N° Orden
    private String activo;        // Activo
    private String fechaIntervencion;   // Fecha intervencion
    private String codigoCatastro;      // codigo catastro
    private String latitud;             // latitud
    private String longitud;            // longitud
    private String direccion;           // Direccion
    private String tipoActivo;                // Tipo
    private String diametro1;           // diametro1
    private String diametro2;           // diametro2
    private String profundidad;         // Profundidad
    private String material;            // Material
    private String clase;               // Clase
    private String estado;              // Estado
    private String nroEmboquillados;      // N°Emboquillados
    private String nroVueltaTotales;      // N° Vueltas totales
    private String nroVueltasAbiertas;     // N° Vueltas abiertas
    private String emplazamientos;      // N° Emplazamientos
    private String operatividad;        // Operatividad
    private String presionAguasArriba;           // P.aguas arriba
    private String presionAguasAbajo;         // P. aguas abajo
    private String longitudActivo;      // Longitud activo
    private String pavimento;           // Pavimento

    public CatastroActivoReporteDTO(
        String nroOrden,
        String activo,
        String fechaIntervencion,
        String codigoCatastro,
        String latitud,
        String longitud,
        String direccion,
        String tipoActivo,
        String diametro1,
        String diametro2,
        String profundidad,
        String material,
        String clase,
        String estado,
        String nroEmboquillados,
        String nroVueltaTotales,
        String nroVueltasAbiertas,
        String emplazamientos,
        String operatividad,
        String presionAguasArriba,
        String presionAguasAbajo,
        String longitudActivo,
        String pavimento
    ) {
        this.nroOrden = nroOrden;
        this.activo = activo;
        this.fechaIntervencion = fechaIntervencion;
        this.codigoCatastro = codigoCatastro;
        this.latitud = latitud;
        this.longitud = longitud;
        this.direccion = direccion;
        this.tipoActivo = tipoActivo;
        this.diametro1 = diametro1;
        this.diametro2 = diametro2;
        this.profundidad = profundidad;
        this.material = material;
        this.clase = clase;
        this.estado = estado;
        this.nroEmboquillados = nroEmboquillados;
        this.nroVueltaTotales = nroVueltaTotales;
        this.nroVueltasAbiertas = nroVueltasAbiertas;
        this.emplazamientos = emplazamientos;
        this.operatividad = operatividad;
        this.presionAguasArriba = presionAguasArriba;
        this.presionAguasAbajo = presionAguasAbajo;
        this.longitudActivo = longitudActivo;
        this.pavimento = pavimento;
    }
}