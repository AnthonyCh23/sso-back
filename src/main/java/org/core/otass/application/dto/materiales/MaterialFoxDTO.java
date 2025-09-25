package org.core.otass.application.dto.materiales;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MaterialFoxDTO {
    @JsonProperty("idbien")
    private String idBien;

    @JsonProperty("tipofami")
    private String tipoFami;

    @JsonProperty("grupo")
    private String grupo;

    @JsonProperty("subgrupo")
    private String subGrupo;

    @JsonProperty("sec_bien")
    private String secBien;

    @JsonProperty("idtipstock")
    private String idTipStock;

    @JsonProperty("idtipomat")
    private String idTipoMat;

    @JsonProperty("desc_mat")
    private String descMat;

    @JsonProperty("unimed")
    private String uniMed;

    @JsonProperty("especifica")
    private String especifica;

    @JsonProperty("precmerc")
    private BigDecimal precMerc;

    @JsonProperty("precmercd")
    private BigDecimal precMercd;

    @JsonProperty("feulpreme")
    private LocalDate feUlPreMe;

    @JsonProperty("fecha_act")
    private LocalDate fechaAct;

    @JsonProperty("claseabc")
    private String claseAbc;

    @JsonProperty("estado")
    private String estado;

    @JsonProperty("usr_cod")
    private String usrCod;

    @JsonProperty("codanter")
    private String codAnter;

    @JsonProperty("feccrea")
    private LocalDate fecCrea;

    @JsonProperty("precmercacm")
    private BigDecimal precMercAcm;

    @JsonProperty("fecultmov")
    private LocalDate fecUltMov;

    @JsonProperty("oricompra")
    private String oriCompra;

    @JsonProperty("serie")
    private String serie;

    @JsonProperty("precvent")
    private BigDecimal precVent;

    @JsonProperty("reqserie")
    private String reqSerie;

    @JsonProperty("prefijo1")
    private String prefijo1;

    @JsonProperty("prefijo2")
    private String prefijo2;

    @JsonProperty("prefijo3")
    private String prefijo3;

    @JsonProperty("prefijo4")
    private String prefijo4;

    @JsonProperty("impcarg")
    private String impCarg;

    @JsonProperty("impcars")
    private String impCarS;

    @JsonProperty("indoferta")
    private String indOferta;

    @JsonProperty("porvene")
    private BigDecimal porVene;

    @JsonProperty("porvenc")
    private BigDecimal porVenc;

    @JsonProperty("codpaso")
    private String codPaso;

    @JsonProperty("pormargen")
    private BigDecimal porMargen;

    @JsonProperty("pordescto")
    private BigDecimal porDescto;

    @JsonProperty("iactivo")
    private String iActivo;

    @JsonProperty("cosserv")
    private BigDecimal cosServ;

    @JsonProperty("reqserv")
    private String reqServ;

    @JsonProperty("maruti")
    private BigDecimal marUti;

    @JsonProperty("indprod")
    private BigDecimal indProd;

    @JsonProperty("pack")
    private String pack;

    @JsonProperty("sunatttmt")
    private String sunatTtmt;

    @JsonProperty("codsbn")
    private String codSbn;

    @JsonProperty("codcubso")
    private String codCubso;

    @JsonProperty("ctactble")
    private String ctaCtble;

    @JsonProperty("saldo")
    private BigDecimal saldo;

    @JsonProperty("conper")
    private BigDecimal conPer;
    
}
