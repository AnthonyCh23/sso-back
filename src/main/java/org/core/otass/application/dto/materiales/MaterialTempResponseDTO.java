package org.core.otass.application.dto.materiales;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MaterialTempResponseDTO {
    private String idBien;
    private String descMat;
    private String especifica;
    private String grupo;
    private String idTipoMat;
    private String uniMed;
}
