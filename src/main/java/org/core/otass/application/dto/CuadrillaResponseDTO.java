package org.core.otass.application.dto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CuadrillaResponseDTO {
    private Integer id;
    private Integer epsId;
    private Integer tipoCuadrillaId;
    private Integer tipoOrdenId;
    private Integer turnoId;
    private Integer usuarioRegistraId;
    private String nombre;
    private String placaVehiculo;
    private Integer tipoMovilidadId;
    private Integer placaId;
    private BigDecimal cantidadCombustible;
    private Integer iconoId;
    private Integer colorId;
    private Integer tecnicoEncargadoId;
    private String nroTelefonoEncargado;
    private Integer dispositivoMovilId;
    private String nroTelefonoDispositivoMovil;

    @JsonProperty("miembros")
    private List<PersonalCuadrillaDTO> miembros;

    @JsonProperty("imagenesBase64")
    private List<ArchivoAdjuntoResponseDTO> archivosAdjuntos;
}
