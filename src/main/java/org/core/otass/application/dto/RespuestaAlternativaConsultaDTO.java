package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RespuestaAlternativaConsultaDTO {
    private Integer idAlternativa;
    private String valor;
}
