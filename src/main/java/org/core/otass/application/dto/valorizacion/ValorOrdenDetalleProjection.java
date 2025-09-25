package org.core.otass.application.dto.valorizacion;



public interface  ValorOrdenDetalleProjection {
    Integer getNValorOrdenId();
    Integer getNTipoValor();
    Integer getNPersonalId();
    Integer getNCargoId();
    Double getNValorMedida();
    String getCSufijo();
    Double getNCosto();
    Double getNTotal();
}
