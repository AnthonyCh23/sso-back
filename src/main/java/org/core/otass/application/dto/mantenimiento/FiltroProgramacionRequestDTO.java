package org.core.otass.application.dto.mantenimiento;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FiltroProgramacionRequestDTO {
    private Integer epsId;
    private Integer anio;
    private Integer accesorioId;
    private String accesorioCodigo;
}
