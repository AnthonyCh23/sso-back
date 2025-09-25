package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArchivoAdjuntoResponseDTO {
    private Integer id;
    private String archivoBase64;
    private String nombreArchivo;
    private Boolean esEliminado = false;
    private String nombreOriginalArchivo;
}
