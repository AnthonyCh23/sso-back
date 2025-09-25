package org.core.otass.application.dto.catastro;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CatastroListadoDTO {
    private Integer id;
    private String nroCatastro;
    private String codCatastro;
    private String nroOrden;
    private String activoCatastro;
    private String estadoCatastro;
    private String colorEstado;
    private LocalDateTime fechaCreacion;

}
