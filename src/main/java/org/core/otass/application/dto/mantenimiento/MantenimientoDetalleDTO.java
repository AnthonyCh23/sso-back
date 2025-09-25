package org.core.otass.application.dto.mantenimiento;

import java.math.BigDecimal;
import java.util.List;

public record MantenimientoDetalleDTO(
    Integer id,
    String numeroOrden,
    Integer epsId,
    Integer tipoMantenimientoId,
    String mantenimientoCodigo,
    String mantenimientoIdentificador,
    Integer anio,
    Integer accesorioId,
    String accesorioCodigo,
    String accesorioNombre,
    String direccion,
    String referencia,
    BigDecimal latitud,
    BigDecimal longitud,
    String circuito,
    String ubigeo,
    Integer tipoServicioId,
    Integer servicioId,
    Integer tipoProgramacionId,
    Integer cantidadDias,
    Integer cantidadProgramacion,
    Integer colorId,
    List<ProgramacionResumenDTO> programaciones
) {}
