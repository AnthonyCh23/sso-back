package org.core.otass.application.dto.materiales;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class MaterialRequestDTO {
    private Integer epsId;
    private String codigo;
    private String familia;
    private String grupoBien;
    private String subGrupo;
    private String secuencia;
    private String nombre;
    private String descripcion;
    private String unidadMedida;
    private String tipoMaterial;
    private BigDecimal precioPromedio;
    private Integer stockMinimo;
    private Boolean esActivo;
    private Integer categoriaId;
    private String marca;
}
