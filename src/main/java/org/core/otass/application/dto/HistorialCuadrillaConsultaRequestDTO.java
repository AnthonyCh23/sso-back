package org.core.otass.application.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistorialCuadrillaConsultaRequestDTO {
    private Integer idCuadrilla;
    private Integer idEps;
    private LocalDateTime fechaDesde;
    private LocalDateTime fechaHasta;
    private Integer  pagina;
    private Integer  tamanioPagina;
}
