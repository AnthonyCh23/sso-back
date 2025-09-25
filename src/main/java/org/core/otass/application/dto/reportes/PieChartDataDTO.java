package org.core.otass.application.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PieChartDataDTO {
    private String label;
    private Double value;
}