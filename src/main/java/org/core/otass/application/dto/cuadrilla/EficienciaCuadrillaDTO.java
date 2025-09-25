package org.core.otass.application.dto.cuadrilla;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EficienciaCuadrillaDTO {
    private String tipoOrden;
    private int cantidadOrdenes;
    private Long tiempoPromedioMinutos; // Usa Long para permitir null

    public String getTiempoPromedioMinutosStr() {
        return tiempoPromedioMinutos == null ? "Sin datos" : tiempoPromedioMinutos.toString();
    }
}
