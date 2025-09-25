package org.core.otass.application.dto;

import lombok.Data;

@Data
public class PersonalFiltroDTO {
    private Integer epsId;
    private Integer cargoId;
    private Integer nTipoDocumentoId;
    private String tipoDocumento; // si tienes un campo específico para tipo de documento
    private String numeroDocumento;
    private String apellido; // para búsqueda LIKE
    private Boolean esEliminado; // 0: activo, 1: eliminado
    private String apellidoPaterno;
    private String primerNombre;
}
