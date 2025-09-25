package org.core.otass.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO modelo request de Perfil")
public class PerfilRegistroRequestDTO {
    private Integer id;
    private String  nombre;
    private String  nemonico;
    private String  descripcion;
    private Boolean estado;
    private Integer sistema;
    private Integer perId;
    private Integer epsId;
    private Integer paginaActual;
    private Integer itemsPorPagina;
}
