package org.core.otass.application.dto.catastro;

import java.time.LocalDateTime;

import org.core.otass.application.dto.UTMDatosDTO;

public class DatosActivosCatastroDTO {
    private String tipoActivo;
    private String descripcion;
    private Double latitud;
    private Double longitud;
    private String direccion;
    private String referencia;
    private String sectorOperacional;
    private String activoOrigen;
    private LocalDateTime fechaIntervencion;
    private String codigoCatastro;
    private String diametro1;
    private String diametro2;
    private String profundidad;
    private String material;
    private String clase;
    private String estado;
    private String emboquillado;
    private String vueltasTotales;
    private String vueltasAbierta;
    private String emplazamiento;
    private String operatividad;
    private String presionUp;
    private String presionDown;
    private String nroOrden;
    private String estadoCatastro;
    private String colorEstado;
    private String nroCatastro;
    private String unidadDiametro1;
    private String unidadDiametro2;
    private String descDiametro1;
    private String descDiametro2;
    private String descClase;
    private Integer idActivo;
    private Double longitudActivo;
    private String tipoCatastro;
    private String pavimento;
    private UTMDatosDTO utm;


    // Constructor vacío
    public DatosActivosCatastroDTO() {}

    // Constructor completo
    public DatosActivosCatastroDTO(String tipoActivo, String descripcion, Double latitud, Double longitud,
                                  String direccion, String referencia, String sectorOperacional,
                                  String activoOrigen, LocalDateTime fechaIntervencion, String codigoCatastro,
                                  String diametro1, String diametro2, String profundidad, String material,
                                  String clase, String estado, String emboquillado, String vueltasTotales,
                                  String vueltasAbierta, String emplazamiento, String operatividad,
                                  String presionUp, String presionDown, String nroOrden, String estadoCatastro,
                                  String colorEstado, String nroCatastro, String unidadDiametro1,
                                  String unidadDiametro2, String descDiametro1, String descDiametro2,
                                  String descClase, Integer idActivo, Double longitudActivo,
                                  String tipoCatastro,String pavimento, UTMDatosDTO utm) {
        this.tipoActivo = tipoActivo;
        this.descripcion = descripcion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.direccion = direccion;
        this.referencia = referencia;
        this.sectorOperacional = sectorOperacional;
        this.activoOrigen = activoOrigen;
        this.fechaIntervencion = fechaIntervencion;
        this.codigoCatastro = codigoCatastro;
        this.diametro1 = diametro1;
        this.diametro2 = diametro2;
        this.profundidad = profundidad;
        this.material = material;
        this.clase = clase;
        this.estado = estado;
        this.emboquillado = emboquillado;
        this.vueltasTotales = vueltasTotales;
        this.vueltasAbierta = vueltasAbierta;
        this.emplazamiento = emplazamiento;
        this.operatividad = operatividad;
        this.presionUp = presionUp;
        this.presionDown = presionDown;
        this.nroOrden = nroOrden;
        this.estadoCatastro = estadoCatastro;
        this.colorEstado = colorEstado;
        this.nroCatastro = nroCatastro;
        this.unidadDiametro1 = unidadDiametro1;
        this.unidadDiametro2 = unidadDiametro2;
        this.descDiametro1 = descDiametro1;
        this.descDiametro2 = descDiametro2;
        this.descClase = descClase;
        this.idActivo = idActivo;
        this.longitudActivo = longitudActivo;
        this.tipoCatastro = tipoCatastro;
        this.pavimento = pavimento;
        this.utm = utm;
    }
    // Getters y setters
    public String getTipoActivo() {
        return tipoActivo;
    }
    public void setTipoActivo(String tipoActivo) {
        this.tipoActivo = tipoActivo;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public Double getLatitud() {
        return latitud;
    }
    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }
    public Double getLongitud() {
        return longitud;
    }
    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    public String getReferencia() {
        return referencia;
    }
    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }
    public String getSectorOperacional() {
        return sectorOperacional;
    }
    public void setSectorOperacional(String sectorOperacional) {
        this.sectorOperacional = sectorOperacional;
    }
    public String getActivoOrigen() {
        return activoOrigen;
    }
    public void setActivoOrigen(String activoOrigen) {
        this.activoOrigen = activoOrigen;
    }
    public LocalDateTime getFechaIntervencion() {
        return fechaIntervencion;
    }
    public void setFechaIntervencion(LocalDateTime fechaIntervencion) {
        this.fechaIntervencion = fechaIntervencion;
    }
    public String getCodigoCatastro() {
        return codigoCatastro;
    }
    public void setCodigoCatastro(String codigoCatastro) {
        this.codigoCatastro = codigoCatastro;
    }
    public String getDiametro1() {
        return diametro1;
    }
    public void setDiametro1(String diametro1) {
        this.diametro1 = diametro1;
    }
    public String getDiametro2() {
        return diametro2;
    }
    public void setDiametro2(String diametro2) {
        this.diametro2 = diametro2;
    }
    public String getProfundidad() {
        return profundidad;
    }
    public void setProfundidad(String profundidad) {
        this.profundidad = profundidad;
    }
    public String getMaterial() {
        return material;
    }
    public void setMaterial(String material) {
        this.material = material;
    }
    public String getClase() {
        return clase;
    }
    public void setClase(String clase) {
        this.clase = clase;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
    public String getEmboquillado() {
        return emboquillado;
    }
    public void setEmboquillado(String emboquillado) {
        this.emboquillado = emboquillado;
    }
    public String getVueltasTotales() {
        return vueltasTotales;
    }
    public void setVueltasTotales(String vueltasTotales) {
        this.vueltasTotales = vueltasTotales;
    }
    public String getVueltasAbierta() {
        return vueltasAbierta;
    }
    public void setVueltasAbierta(String vueltasAbierta) {
        this.vueltasAbierta = vueltasAbierta;
    }
    public String getEmplazamiento() {
        return emplazamiento;
    }
    public void setEmplazamiento(String emplazamiento) {
        this.emplazamiento = emplazamiento;
    }
    public String getOperatividad() {
        return operatividad;
    }
    public void setOperatividad(String operatividad) {
        this.operatividad = operatividad;
    }
    public String getPresionUp() {
        return presionUp;
    }
    public void setPresionUp(String presionUp) {
        this.presionUp = presionUp;
    }
    public String getPresionDown() {
        return presionDown;
    }
    public void setPresionDown(String presionDown) {
        this.presionDown = presionDown;
    }
    public String getNroOrden() {
        return nroOrden;
    }
    public void setNroOrden(String nroOrden) {
        this.nroOrden = nroOrden;
    }
    public String getEstadoCatastro() {
        return estadoCatastro;
    }
    public void setEstadoCatastro(String estadoCatastro) {
        this.estadoCatastro = estadoCatastro;
    }
    public String getColorEstado() {
        return colorEstado;
    }
    public void setColorEstado(String colorEstado) {
        this.colorEstado = colorEstado;
    }
    public String getNroCatastro() {
        return nroCatastro;
    }
    public void setNroCatastro(String nroCatastro) {
        this.nroCatastro = nroCatastro;
    }
    public String getUnidadDiametro1() {
        return unidadDiametro1;
    }
    public void setUnidadDiametro1(String unidadDiametro1) {
        this.unidadDiametro1 = unidadDiametro1;
    }
    public String getUnidadDiametro2() {
        return unidadDiametro2;
    }
    public void setUnidadDiametro2(String unidadDiametro2) {
        this.unidadDiametro2 = unidadDiametro2;
    }
    public String getDescDiametro1() {
        return descDiametro1;
    }
    public void setDescDiametro1(String descDiametro1) {
        this.descDiametro1 = descDiametro1;
    }
    public String getDescDiametro2() {
        return descDiametro2;
    }
    public void setDescDiametro2(String descDiametro2) {
        this.descDiametro2 = descDiametro2;
    }
    public String getDescClase() {
        return descClase;
    }
    public void setDescClase(String descClase) {
        this.descClase = descClase;
    }
    public Integer getIdActivo() {
        return idActivo;
    }
    public void setIdActivo(Integer idActivo) {
        this.idActivo = idActivo;
    }
    public Double getLongitudActivo() {
        return longitudActivo;
    }
    public void setLongitudActivo(Double longitudActivo) {
        this.longitudActivo = longitudActivo;
    }
    public String getTipoCatastro() {
        return tipoCatastro;
    }
    public void setTipoCatastro(String tipoCatastro) {
        this.tipoCatastro = tipoCatastro;
    }
    public String getPavimento() {
        return pavimento;
    }
    public void setPavimento(String pavimento) {
        this.pavimento = pavimento;
    }
    public UTMDatosDTO getUtm() {
        return utm;
    }
    public void setUtm(UTMDatosDTO utm) {
        this.utm = utm;
    }
    

}
