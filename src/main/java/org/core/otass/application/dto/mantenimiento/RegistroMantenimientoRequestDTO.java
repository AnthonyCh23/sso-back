package org.core.otass.application.dto.mantenimiento;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class RegistroMantenimientoRequestDTO {
    private Integer mantenimientoId;
    private Integer epsId;
    private String mantenimientoCodigo;
    private String mantenimientoIdentificador;
    private Integer anio;
    private Integer accesorioId;
    private String accesorioCodigo;
    private String accesorioNombre;
    private String direccion;
    private String referencia;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private String circuito;
    private String ubigeo;
    private Integer colorId;
    private Integer tipoServicioId;
    private Integer cantidadDias;
    private Integer cantidadProgramacion;
    private Integer servicioId;
    private Integer tipoProgramacionId;
    private Integer usuarioRegistraId;
    private List<ProgramacionDTO> programaciones;
}
