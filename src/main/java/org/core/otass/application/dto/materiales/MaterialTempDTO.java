package org.core.otass.application.dto.materiales;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class MaterialTempDTO {
    private String idBien;
    private String tipoFami;
    private String grupo;
    private String subGrupo;
    private String secBien;
    private String idTipStock;
    private String idTipoMat;
    private String descMat;
    private String uniMed;
    private String especifica;
    private BigDecimal precMerc;
    private BigDecimal precMercd;
    private LocalDate feUlPreMe;
    private LocalDate fechaAct;
    private String claseAbc;
    private String estado;
    private String usrCod;
    private String codAnter;
    private LocalDate fecCrea;
    private BigDecimal precMercAcm;
    private LocalDate fecUltMov;
    private String oriCompra;
    private String serie;
    private BigDecimal precVent;
    private String reqSerie;
    private String prefijo1;
    private String prefijo2;
    private String prefijo3;
    private String prefijo4;
    private String impCarg;
    private String impCarS;
    private String indOferta;
    private BigDecimal porVene;
    private BigDecimal porVenc;
    private String codPaso;
    private BigDecimal porMargen;
    private BigDecimal porDescto;
    private String iActivo;
    private BigDecimal cosServ;
    private String reqServ;
    private BigDecimal marUti;
    private BigDecimal indProd;
    private String pack;
    private String sunatTtmt;
    private String codSbn;
    private String codCubso;
    private String ctaCtble;
    private BigDecimal saldo;
    private BigDecimal conPer;
}
