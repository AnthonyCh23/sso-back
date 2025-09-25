package org.core.otass.application.dto.materiales;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaterialDTO {
    private Integer id;
    private String codigo;
    private String familia;
    private String grupoBien;
    private String subGrupo;
    private String secuencia;
    private String nombre;
    private String descripcion;
    private String unidadMedida;
    private String codigoUnidadMedida;
    private String tipoMaterial;
    private BigDecimal precioPromedio;
    private Integer stockMinimo;
    private Boolean esActivo;
    private String nombreEstado;
    private Integer categoriaId;
    private String marca;
}
