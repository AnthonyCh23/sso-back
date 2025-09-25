package org.core.otass.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "MaterialTemp")
@Data
public class MaterialTempEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nMaterialId")
    private Integer materialId;

    @Column(name = "cIdBien", nullable = false)
    private String idBien;

    @Column(name = "cTipoFami")
    private String tipoFami;

    @Column(name = "cGrupo")
    private String grupo;

    @Column(name = "cSubGrupo")
    private String subGrupo;

    @Column(name = "cSecBien")
    private String secBien;

    @Column(name = "cIdTipStock")
    private String idTipStock;

    @Column(name = "cIdTipoMat")
    private String idTipoMat;

    @Column(name = "cDescMat")
    private String descMat;

    @Column(name = "cUniMed")
    private String uniMed;

    @Column(name = "cEspecifica")
    private String especifica;

    @Column(name = "nPrecMerc")
    private BigDecimal precMerc;

    @Column(name = "nPrecMercd")
    private BigDecimal precMercd;

    @Column(name = "dFeUlPreMe")
    private LocalDate feUlPreMe;

    @Column(name = "dFechaAct")
    private LocalDate fechaAct;

    @Column(name = "cClaseAbc")
    private String claseAbc;

    @Column(name = "cEstado")
    private String estado;

    @Column(name = "cUsrCod")
    private String usrCod;

    @Column(name = "cCodAnter")
    private String codAnter;

    @Column(name = "dFecCrea")
    private LocalDate fecCrea;

    @Column(name = "nPrecMercAcm")
    private BigDecimal precMercAcm;

    @Column(name = "dFecUltMov")
    private LocalDate fecUltMov;

    @Column(name = "cOriCompra")
    private String oriCompra;

    @Column(name = "cSerie")
    private String serie;

    @Column(name = "nPrecVent")
    private BigDecimal precVent;

    @Column(name = "cReqSerie")
    private String reqSerie;

    @Column(name = "cPrefijo1")
    private String prefijo1;

    @Column(name = "cPrefijo2")
    private String prefijo2;

    @Column(name = "cPrefijo3")
    private String prefijo3;

    @Column(name = "cPrefijo4")
    private String prefijo4;

    @Column(name = "cImpCarg")
    private String impCarg;

    @Column(name = "cImpCarS")
    private String impCarS;

    @Column(name = "cIndOferta")
    private String indOferta;

    @Column(name = "nPorVene")
    private BigDecimal porVene;

    @Column(name = "nPorVenc")
    private BigDecimal porVenc;

    @Column(name = "cCodPaso")
    private String codPaso;

    @Column(name = "nPorMargen")
    private BigDecimal porMargen;

    @Column(name = "nPorDescto")
    private BigDecimal porDescto;

    @Column(name = "cIActivo")
    private String iActivo;

    @Column(name = "nCosServ")
    private BigDecimal cosServ;

    @Column(name = "cReqServ")
    private String reqServ;

    @Column(name = "nMarUti")
    private BigDecimal marUti;

    @Column(name = "nIndProd")
    private BigDecimal indProd;

    @Column(name = "cPack")
    private String pack;

    @Column(name = "cSunatTtmt")
    private String sunatTtmt;

    @Column(name = "cCodSbn")
    private String codSbn;

    @Column(name = "cCodCubso")
    private String codCubso;

    @Column(name = "cCtaCtble")
    private String ctaCtble;

    @Column(name = "nSaldo")
    private BigDecimal saldo;

    @Column(name = "nConPer")
    private BigDecimal conPer;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado = false;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
