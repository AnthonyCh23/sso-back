package org.core.otass.application.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CostosBreakdownDTO {
    private Double sumaRH;
    private Double sumaRQ;
    private Double sumaMT;
}