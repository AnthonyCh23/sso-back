package org.core.otass.application.dto.valorizacion;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

@Data
public class ListarValorOrdenTrabajoRequestDTO {
    private Integer epsId;
    private String numeroOrden;
    private Integer tipoOrdenId;
    private Integer areaEncargadoId;
    private Integer pagina;
    private Integer tamanioPagina;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaDesde;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaHasta;

}
