package org.core.otass.infrastructure.persistence.projection;

public interface PersonalCuadrillaProjection {
    Integer getPersonalId();
    String getNombreCompleto();
    String getCelular();
    Double getPorcentajeOrdenesFinalizadas();
}
