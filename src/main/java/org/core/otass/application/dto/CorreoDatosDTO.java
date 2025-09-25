package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "DTO para obtener datos para los correos")
public class CorreoDatosDTO {

    @Schema(example = "1")
    private Integer epsId;
    
    @Schema(example = "Cuadrilla 02")
    private String nombreCuadrilla;

    @Schema(example = "yancarlos.minaya@sesitdigital.com")
    private String correoNotificacion;

    @Schema(example = "Joel Osw Gallegos Guillen")
    private String usuarioReporta;

    @Schema(example = "CAMION")
    private String tipoMovilidad;

    @Schema(example = "47: EAC-410")
    private String numeroPlaca;

    public CorreoDatosDTO(){
        
    }

    public CorreoDatosDTO(Integer epsId, String nombreCuadrilla, String correoNotificacion,
                          String usuarioReporta, String tipoMovilidad, String numeroPlaca) {
        this.epsId = epsId;
        this.nombreCuadrilla = nombreCuadrilla;
        this.correoNotificacion = correoNotificacion;
        this.usuarioReporta = usuarioReporta;
        this.tipoMovilidad = tipoMovilidad;
        this.numeroPlaca = numeroPlaca;
    }

}
