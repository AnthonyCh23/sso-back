package org.core.otass.application.dto.catastro;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CatastroActivoRequestDTO {
    private String codigo;
    private Integer tipoActivoId;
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
    private Integer materialId;
    private String clase;
    private Integer estadoId;
    private String nEmboquillados;
    private String vueltasTotales;
    private String vueltasAbierta;
    private Integer emplazamientoId;
    private Integer operatividadId;
    private String presionUp;
    private String presionDown;
    private Integer ordenTrabajoId;
    private Integer epsId;
    private Integer unidadMedidaDiametro1;
    private Integer unidadMedidaDiametro2;
    private Integer diametroId1;
    private Integer diametroId2;
    private Integer claseId;
    private Double longitudActivo;
    private Integer tipoCatastroId;
    private Integer pavimentoId;

}
