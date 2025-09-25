package org.core.otass.application.dto;

import lombok.Data;
import java.util.List;
@Data
public class AsociarEmpresaUsuRequestDTO {
    
    private Integer usuarioId;
    private Integer usuarioReg;
    private Integer empresaId;
    private List<EmpresaporSistemaDTO> lstSistemaporUsuario;   
}
