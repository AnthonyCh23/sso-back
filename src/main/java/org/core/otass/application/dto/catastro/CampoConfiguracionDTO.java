package org.core.otass.application.dto.catastro;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampoConfiguracionDTO {

    private Integer idCampo;        // nIdCampoCatastro
    private String nombreCampo;     // cNombre
    private String codigoCampo;     // cCodigo
    private Boolean aplica;         // bAplica
    private Boolean obligatorio;    // bEsObligatorio
    private String rangoValor;        // cRangoValor
    private String codigoMaestro;   // cCodigoMaestro
}
