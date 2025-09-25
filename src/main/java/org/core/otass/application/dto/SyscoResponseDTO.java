package org.core.otass.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class SyscoResponseDTO {
    private String codsuc;
    private String codsector;
    private String codmza;
    private String nrolote;
    private String nrosublote;
    private String codrutadistribucion;
    private String nroordenrutadist;
    private String codcliente;
    private String cliente;
    private String dni;
    private String ruc;
    private String estadoservicio;
    private String tiposervicio;
    private String tdir;
    private String dir;
    private String nrocalle;
    private String zona;
    private String estado;
    private String nomtar;
    private String ts;
    private String nromed;
    private String per;
    @JsonProperty("deuda_mes")
    private String deudames;
    @JsonProperty("deuda_anterior")
    private String deudaanterior;
    @JsonProperty("nro_meses")
    private String nromeses;
    private String fechavencmto;
    private String email;
    private String telefono;
    private String usuario;
    private String clave;
    private String codemp;
    private String codciclo;
    private String fechacorte;
    private String benef;
    private String nrorefintempo;
    private String nropedido;
    private String nrosolinspec;
    @JsonProperty("fechareg_rec")
    private String fecharegrec;
    private String flagnuevousu;
    private String nrofacturacion;
    private String aceptar;
    private String mostrarQR;
    private String ubigeo;
    private String latitud;
    private String longitud;
    
}
